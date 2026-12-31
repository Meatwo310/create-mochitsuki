package net.meatwo310.create_mochitsuki;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Lets a regular Mechanical Arm knead mochi inside a basin below a Mechanical Press.
 *
 * <p>An arm that reaches an input and finds nothing to take withdraws and searches again. Kneading on arrival and
 * then reporting an empty basin therefore makes the arm dip into the same basin between the strokes of the press.
 */
public class KneadingBasinPoint extends ArmInteractionPoint {
    private static final int NO_SLOT = -1;

    private boolean approaching;

    public KneadingBasinPoint(ArmInteractionPointType type, Level level, BlockPos pos, BlockState state) {
        super(type, level, pos, state);
    }

    /** Only called while an arm is moving towards this point to take an item. */
    @Override
    public void keepAlive() {
        approaching = true;
    }

    /** The first call after {@link #keepAlive()} means that the arm has just arrived. */
    @Override
    public int getSlotCount(ArmBlockEntity arm) {
        if (approaching) {
            approaching = false;
            if (knead(arm)) return 0;
        }
        return super.getSlotCount(arm);
    }

    @Override
    public ItemStack extract(ArmBlockEntity arm, int slot, int amount, boolean simulate) {
        IItemHandler basin = getHandler(arm);
        if (basin == null || !isBelowPress()) return super.extract(arm, slot, amount, simulate);

        ItemStack stack = basin.getStackInSlot(slot);
        if (stack.is(ModContent.INCOMPLETE_MOCHI) || stack.is(ModContent.MOCHI_DOUGH)) {
            // Attract the arm with the final product, so that it only starts when its output accepts mochi.
            return simulate && slot == findKneadableSlot(basin) ? ModContent.MOCHI.toStack() : ItemStack.EMPTY;
        }
        return super.extract(arm, slot, amount, simulate);
    }

    private boolean knead(ArmBlockEntity arm) {
        IItemHandler basin = getHandler(arm);
        if (basin == null || !isBelowPress()) return false;
        int slot = findKneadableSlot(basin);
        if (slot == NO_SLOT) return false;

        ItemStack result = kneaded(basin.getStackInSlot(slot));
        basin.extractItem(slot, 1, false);
        ItemHandlerHelper.insertItem(basin, result, false);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, pos, SoundEvents.SLIME_BLOCK_PLACE, SoundSource.BLOCKS, 0.75F, 1.2F);
            serverLevel.sendParticles(
                    new ItemParticleOption(ParticleTypes.ITEM, result),
                    pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5,
                    8, 0.15, 0.05, 0.15, 0.03
            );
        }
        return true;
    }

    /**
     * Works on one mochi at a time and waits until the finished one is taken out, which keeps the press and the arm
     * alternating even with a stack of dough.
     */
    private static int findKneadableSlot(IItemHandler basin) {
        int incompleteSlot = NO_SLOT;
        int doughSlot = NO_SLOT;
        for (int slot = 0; slot < basin.getSlots(); slot++) {
            ItemStack stack = basin.getStackInSlot(slot);
            if (stack.is(ModContent.MOCHI)) return NO_SLOT;
            if (incompleteSlot == NO_SLOT && stack.is(ModContent.INCOMPLETE_MOCHI)) incompleteSlot = slot;
            if (doughSlot == NO_SLOT && stack.is(ModContent.MOCHI_DOUGH)) doughSlot = slot;
        }

        int slot = incompleteSlot != NO_SLOT ? incompleteSlot : doughSlot;
        return slot != NO_SLOT && canKnead(basin, basin.getStackInSlot(slot)) ? slot : NO_SLOT;
    }

    private static boolean canKnead(IItemHandler basin, ItemStack stack) {
        if (stack.is(ModContent.INCOMPLETE_MOCHI) && !IncompleteMochiItem.needsKneading(stack)) return false;
        return ItemHandlerHelper.insertItem(basin, kneaded(stack), true).isEmpty();
    }

    private static ItemStack kneaded(ItemStack stack) {
        return IncompleteMochiItem.atStep(stack.is(ModContent.INCOMPLETE_MOCHI)
                ? IncompleteMochiItem.getStep(stack) + 1
                : IncompleteMochiItem.FIRST_STEP);
    }

    private boolean isBelowPress() {
        return level.getBlockEntity(pos.above(2)) instanceof MechanicalPressBlockEntity;
    }

    public static class Type extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return BasinBlock.isBasin(level, pos);
        }

        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new KneadingBasinPoint(this, level, pos, state);
        }

        /** Takes precedence over Create's own basin type. */
        @Override
        public int getPriority() {
            return 100;
        }
    }
}
