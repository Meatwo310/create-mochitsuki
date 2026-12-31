package net.meatwo310.create_mochitsuki.client;

import com.simibubi.create.foundation.gui.AllGuiTextures;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.meatwo310.create_mochitsuki.Constants;
import net.meatwo310.create_mochitsuki.ModContent;
import net.meatwo310.create_mochitsuki.ModUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;

/** Shows the whole process on one page, since kneading is done by the arm and has no recipe of its own. */
public class MochitsukiCategory extends AbstractRecipeCategory<MochitsukiCategory.Mochitsuki> {
    public static final RecipeType<Mochitsuki> TYPE =
            RecipeType.create(Constants.MODID, "mochitsuki", Mochitsuki.class);

    private static final int WIDTH = 177;
    private static final int HEIGHT = 100;

    private final AnimatedMochitsuki animation = new AnimatedMochitsuki();

    public MochitsukiCategory(IGuiHelper guiHelper) {
        super(
                TYPE,
                Component.translatable("jei.create_mochitsuki.mochitsuki"),
                guiHelper.createDrawableItemStack(ModContent.MOCHI.toStack()),
                WIDTH,
                HEIGHT
        );
    }

    /** Required for bookmarks. */
    @Override
    public ResourceLocation getRegistryName(Mochitsuki recipe) {
        return ModUtils.loc("mochitsuki");
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Mochitsuki recipe, IFocusGroup focuses) {
        builder.addInputSlot(12, 51).setStandardSlotBackground().addItemLike(recipe.dough());
        builder.addOutputSlot(147, 51).setStandardSlotBackground().addItemLike(recipe.mochi());

        // Lets players look up this page from a half-pounded mochi.
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT).addItemLike(ModContent.INCOMPLETE_MOCHI);
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemLike(ModContent.INCOMPLETE_MOCHI);
    }

    @Override
    public void draw(
            Mochitsuki recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY
    ) {
        AllGuiTextures.JEI_SHADOW.render(graphics, 81, 68);
        AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 141, 32);
        animation.draw(graphics, 91, 34);

        Font font = Minecraft.getInstance().font;
        Component steps = Component.translatable("jei.create_mochitsuki.mochitsuki.steps");
        graphics.drawString(font, steps, (WIDTH - font.width(steps)) / 2, 89, 0xFF404040, false);
    }

    public record Mochitsuki(ItemLike dough, ItemLike mochi) {}
}
