package net.meatwo310.create_mochitsuki.client;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;
import com.simibubi.create.content.processing.basin.BasinRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.meatwo310.create_mochitsuki.Constants;
import net.meatwo310.create_mochitsuki.ModContent;
import net.meatwo310.create_mochitsuki.ModUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** Only loaded by JEI, which stays optional. */
@JeiPlugin
public class MochitsukiJeiPlugin implements IModPlugin {
    private static final RecipeType<RecipeHolder<BasinRecipe>> PACKING =
            RecipeType.createRecipeHolderType(Create.asResource("packing"));

    @Override
    public ResourceLocation getPluginUid() {
        return ModUtils.loc("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new MochitsukiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MochitsukiCategory.TYPE, List.of(
                new MochitsukiCategory.Mochitsuki(ModContent.MOCHI_DOUGH, ModContent.MOCHI)
        ));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(
                MochitsukiCategory.TYPE, AllBlocks.MECHANICAL_PRESS, AllBlocks.MECHANICAL_ARM, AllBlocks.BASIN
        );
    }

    /** The single strokes of the press all look alike in Create's own category. */
    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        IRecipeManager recipes = runtime.getRecipeManager();
        recipes.hideRecipes(PACKING, recipes.createRecipeLookup(PACKING).get()
                .filter(recipe -> recipe.id().getNamespace().equals(Constants.MODID))
                .toList());
    }
}
