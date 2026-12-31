package net.meatwo310.create_mochitsuki.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.compat.jei.category.animations.AnimatedKinetics;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/** An arm kneading in a basin, taking turns with the press above it. */
public class AnimatedMochitsuki extends AnimatedKinetics {
    private static final int SCALE = 23;
    private static final int CYCLE_TICKS = 60;
    private static final int PRESS_START = 32;

    /** Where the basin is below the press, same as in {@code AnimatedPress}. */
    private static final double BASIN_Y = 1.65;
    private static final double ARM_X = -2;

    // Joint angles as calculated by Create for a resting arm and for one reaching into a basin two blocks away.
    private static final float ARM_BASE_ANGLE = 270;
    private static final float REST_LOWER = 135, REST_UPPER = 45, REST_HEAD = 0;
    private static final float KNEAD_LOWER = 3.6F, KNEAD_UPPER = 180, KNEAD_HEAD = -27.2F;

    @Override
    public void draw(GuiGraphics graphics, int xOffset, int yOffset) {
        float time = AnimationTickHolder.getRenderTime() % CYCLE_TICKS;

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(xOffset, yOffset, 200);
        pose.mulPose(Axis.XP.rotationDegrees(-15.5F));
        pose.mulPose(Axis.YP.rotationDegrees(22.5F));
        drawPress(graphics, pressOffset(time - PRESS_START));
        drawArm(graphics, armReach(time));
        pose.popPose();
    }

    private void drawPress(GuiGraphics graphics, float headOffset) {
        blockElement(shaft(Direction.Axis.Z))
                .rotateBlock(0, 0, getCurrentAngle())
                .scale(SCALE)
                .render(graphics);
        blockElement(AllBlocks.MECHANICAL_PRESS.getDefaultState())
                .scale(SCALE)
                .render(graphics);
        blockElement(AllPartialModels.MECHANICAL_PRESS_HEAD)
                .atLocal(0, headOffset, 0)
                .scale(SCALE)
                .render(graphics);
        blockElement(AllBlocks.BASIN.getDefaultState())
                .atLocal(0, BASIN_Y, 0)
                .scale(SCALE)
                .render(graphics);
    }

    private void drawArm(GuiGraphics graphics, float reach) {
        blockElement(AllPartialModels.ARM_COG)
                .rotateBlock(0, getCurrentAngle(), 0)
                .atLocal(ARM_X, BASIN_Y, 0)
                .scale(SCALE)
                .render(graphics);
        blockElement(AllBlocks.MECHANICAL_ARM.getDefaultState())
                .atLocal(ARM_X, BASIN_Y, 0)
                .scale(SCALE)
                .render(graphics);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.scale(SCALE, SCALE, SCALE);
        pose.translate(ARM_X, BASIN_Y, 0);
        pose.scale(1, -1, 1);

        var joints = TransformStack.of(pose);
        joints.center();
        ArmRenderer.transformBase(joints, ARM_BASE_ANGLE);
        drawJoint(graphics, AllPartialModels.ARM_BASE);
        ArmRenderer.transformLowerArm(joints, Mth.lerp(reach, REST_LOWER, KNEAD_LOWER) - 135);
        drawJoint(graphics, AllPartialModels.ARM_LOWER_BODY);
        ArmRenderer.transformUpperArm(joints, Mth.lerp(reach, REST_UPPER, KNEAD_UPPER) - 90);
        drawJoint(graphics, AllPartialModels.ARM_UPPER_BODY);
        ArmRenderer.transformHead(joints, Mth.lerp(reach, REST_HEAD, KNEAD_HEAD));
        drawJoint(graphics, AllPartialModels.ARM_CLAW_BASE);
        for (int side : new int[]{-1, 1}) {
            pose.pushPose();
            ArmRenderer.transformClawHalf(joints, false, false, side);
            drawJoint(graphics, side > 0 ? AllPartialModels.ARM_CLAW_GRIP_LOWER : AllPartialModels.ARM_CLAW_GRIP_UPPER);
            pose.popPose();
        }
        pose.popPose();
    }

    private void drawJoint(GuiGraphics graphics, PartialModel model) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        // The element flips itself for the screen, but the joints already are.
        pose.scale(1, -1, 1);
        blockElement(model).render(graphics);
        pose.popPose();
    }

    /** 0 while resting, 1 while kneading. */
    private static float armReach(float time) {
        float progress = time < 18 ? Mth.clamp(time / 12, 0, 1) : Mth.clamp((30 - time) / 12, 0, 1);
        return progress * progress * (3 - 2 * progress);
    }

    /** The same stroke as in {@code AnimatedPress}. */
    private static float pressOffset(float time) {
        if (time < 0 || time >= 20) return 0;
        if (time < 10) return time * time * time / 1000;
        return time < 15 ? 1 : (20 - time) / 5;
    }
}
