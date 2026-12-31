package net.meatwo310.create_mochitsuki;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class IncompleteMochiItem extends Item {
    public static final int FIRST_STEP = 1;
    public static final int LAST_STEP = 5;

    public IncompleteMochiItem(Properties properties) {
        super(properties);
    }

    public static ItemStack atStep(int step) {
        ItemStack stack = ModContent.INCOMPLETE_MOCHI.toStack();
        stack.set(ModContent.STEP, step);
        return stack;
    }

    public static int getStep(ItemStack stack) {
        return stack.getOrDefault(ModContent.STEP, FIRST_STEP);
    }

    public static boolean needsKneading(ItemStack stack) {
        return stack.is(ModContent.INCOMPLETE_MOCHI) && getStep(stack) % 2 == 0;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13F * getStep(stack) / (LAST_STEP + 1));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFFC074;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String next = needsKneading(stack) ? "knead" : "pound";
        tooltip.add(Component.translatable("tooltip.create_mochitsuki.next_" + next).withStyle(ChatFormatting.GRAY));
    }
}
