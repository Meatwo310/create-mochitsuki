package net.meatwo310.create_mochitsuki.client;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity.Phase;
import com.simibubi.create.content.kinetics.motor.CreativeMotorBlock;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.kinetics.press.PressingBehaviour.Mode;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.meatwo310.create_mochitsuki.Constants;
import net.meatwo310.create_mochitsuki.IncompleteMochiItem;
import net.meatwo310.create_mochitsuki.ModContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The texts passed here are only used in Ponder's editing mode, the displayed ones are in the language files. */
public class MochitsukiPonderPlugin implements PonderPlugin {
    private static final float SPEED = 48;
    /** The time an arm needs to reach its target at {@link #SPEED}. */
    private static final int ARM_TICKS = 24;
    /** The time a press needs to reach the basin at {@link #SPEED}. */
    private static final int PRESS_TICKS = 20;

    private static final BlockPos BASIN = new BlockPos(3, 1, 2);
    private static final BlockPos PRESS = new BlockPos(3, 3, 2);
    private static final BlockPos ARM = new BlockPos(1, 1, 2);
    private static final BlockPos ARM_MOTOR = new BlockPos(1, 0, 3);
    private static final BlockPos DEPOT = new BlockPos(1, 1, 0);

    @Override
    public String getModId() {
        return Constants.MODID;
    }

    @Override
    public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
        helper.forComponents(
                ModContent.MOCHI_DOUGH.getId(), ModContent.INCOMPLETE_MOCHI.getId(), ModContent.MOCHI.getId()
        ).addStoryBoard("mochitsuki", MochitsukiPonderPlugin::mochitsuki);
    }

    private static void mochitsuki(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        Selection basin = util.select().position(BASIN);
        Selection depot = util.select().position(DEPOT);
        Vec3 armSide = util.vector().blockSurface(ARM, Direction.WEST);
        ItemStack mochi = ModContent.MOCHI.toStack();

        scene.title("mochitsuki", "Pounding Mochi");
        scene.configureBasePlate(0, 0, 5);
        scene.showBasePlate();
        scene.world().setKineticSpeed(util.select().everywhere(), SPEED);
        scene.world().setKineticSpeed(util.select().position(ARM), 0);
        scene.idle(10);

        scene.world().showSection(basin, Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 3, 3, 3), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().position(PRESS), Direction.SOUTH);
        scene.idle(10);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Place a Mechanical Press above a Basin, with one block of space in between")
                .pointAt(util.vector().blockSurface(PRESS, Direction.WEST))
                .placeNearTarget();
        scene.idle(85);

        Selection armMotor = util.select().position(ARM_MOTOR);
        scene.world().showSection(depot, Direction.DOWN);
        scene.world().hideSection(armMotor, Direction.DOWN);
        scene.idle(15);
        scene.world().setBlock(ARM_MOTOR, AllBlocks.CREATIVE_MOTOR.getDefaultState()
                .setValue(CreativeMotorBlock.FACING, Direction.UP), false);
        scene.world().setKineticSpeed(armMotor, SPEED);
        scene.world().showSection(armMotor, Direction.UP);
        scene.world().showSection(util.select().fromTo(ARM, ARM.south()), Direction.DOWN);
        scene.idle(10);
        scene.world().setKineticSpeed(util.select().position(ARM), -SPEED);
        scene.overlay().showOutline(PonderPalette.INPUT, "input", basin, 90);
        scene.overlay().showOutline(PonderPalette.OUTPUT, "output", depot, 90);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Place a Mechanical Arm that takes from the Basin")
                .pointAt(armSide)
                .placeNearTarget();
        scene.idle(100);

        scene.overlay().showControls(util.vector().topOf(BASIN), Pointing.DOWN, 30)
                .withItem(ModContent.MOCHI_DOUGH.toStack());
        scene.idle(35);
        scene.overlay().showText(80)
                .attachKeyFrame()
                .text("Add Mochi Dough to start pounding")
                .pointAt(armSide)
                .placeNearTarget();
        for (int step = IncompleteMochiItem.FIRST_STEP; step <= IncompleteMochiItem.LAST_STEP; step += 2) {
            if (step == IncompleteMochiItem.FIRST_STEP + 2) {
                scene.overlay().showText(80)
                        .attachKeyFrame()
                        .text("Kneading and pounding repeats three times")
                        .pointAt(armSide)
                        .placeNearTarget();
            }
            knead(scene, util, IncompleteMochiItem.atStep(step));
            scene.idle(ARM_TICKS);
            pound(scene, util, step == IncompleteMochiItem.LAST_STEP ? mochi : IncompleteMochiItem.atStep(step + 1));
        }

        scene.overlay().showControls(util.vector().topOf(BASIN), Pointing.DOWN, 40).withItem(mochi);
        scene.overlay().showText(100)
                .attachKeyFrame()
                .text("The Arm then delivers the finished mochi to its output")
                .pointAt(util.vector().blockSurface(DEPOT, Direction.WEST))
                .placeNearTarget();
        scene.idle(50);
        scene.world().instructArm(ARM, Phase.MOVE_TO_INPUT, ItemStack.EMPTY, 0);
        scene.idle(ARM_TICKS);
        scene.world().instructArm(ARM, Phase.SEARCH_OUTPUTS, mochi, -1);
        scene.idle(ARM_TICKS);
        scene.world().instructArm(ARM, Phase.MOVE_TO_OUTPUT, mochi, 0);
        scene.idle(ARM_TICKS);
        scene.world().createItemOnBeltLike(DEPOT, Direction.UP, mochi);
        scene.world().instructArm(ARM, Phase.SEARCH_INPUTS, ItemStack.EMPTY, -1);
        scene.idle(60);
    }

    /** Ends when the arm starts to withdraw. */
    private static void knead(CreateSceneBuilder scene, SceneBuildingUtil util, ItemStack result) {
        scene.world().instructArm(ARM, Phase.MOVE_TO_INPUT, ItemStack.EMPTY, 0);
        scene.idle(ARM_TICKS);
        scene.effects().emitParticles(
                util.vector().of(3.5, 1.7, 2.5),
                scene.effects().simpleParticleEmitter(
                        new ItemParticleOption(ParticleTypes.ITEM, result), util.vector().of(0, 0.1, 0)
                ),
                8, 1
        );
        scene.world().instructArm(ARM, Phase.SEARCH_INPUTS, ItemStack.EMPTY, -1);
    }

    /** Ends when the press is back at the top. */
    private static void pound(CreateSceneBuilder scene, SceneBuildingUtil util, ItemStack result) {
        scene.world().modifyBlockEntity(PRESS, MechanicalPressBlockEntity.class,
                press -> press.getPressingBehaviour().start(Mode.BASIN));
        scene.idle(PRESS_TICKS);
        scene.world().modifyBlockEntity(PRESS, MechanicalPressBlockEntity.class,
                press -> press.getPressingBehaviour()
                        .makeCompactingParticleEffect(util.vector().centerOf(BASIN), result));
        scene.idle(PRESS_TICKS);
    }
}
