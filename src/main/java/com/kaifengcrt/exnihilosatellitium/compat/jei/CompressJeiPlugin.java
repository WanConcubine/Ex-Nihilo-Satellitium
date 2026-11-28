package com.kaifengcrt.exnihilosatellitium.compat.jei;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** JEI: the compressor 4->1 table, plus the arrow-click focus hook. */
@JeiPlugin
public final class CompressJeiPlugin implements IModPlugin {

    public static final RecipeType<CompressRecipe> TYPE =
            RecipeType.create(ExNihiloSatellitium.MOD_ID, "compress", CompressRecipe.class);

    private static IJeiRuntime runtime;

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(ExNihiloSatellitium.MOD_ID, "compress");
    }

    @Override
    public void registerCategories(final IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new CompressRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(final IRecipeRegistration registration) {
        final List<CompressRecipe> recipes = CompressRecipe.all();
        registration.addRecipes(TYPE, recipes);
        ExNihiloSatellitium.LOGGER.info("[jei] registered {} compressor recipes", recipes.size());
    }

    @Override
    public void registerRecipeCatalysts(final IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModItems.ELECTRIC_COMPRESSOR.get()), TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.FUEL_COMPRESSOR.get()), TYPE);
        registration.addRecipeCatalyst(new ItemStack(ModItems.SOLAR_COMPRESSOR.get()), TYPE);
    }

    @Override
    public void onRuntimeAvailable(final IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    /**
     * Shows the compressor category focused on the current input, or the whole
     * category when the input slot is empty.
     */
    public static boolean showFor(final ItemStack input) {
        final IJeiRuntime current = runtime;
        if (current == null) {
            return false;
        }
        if (!input.isEmpty()) {
            final IFocus<ItemStack> focus = current.getJeiHelpers().getFocusFactory()
                    .createFocus(RecipeIngredientRole.INPUT, VanillaTypes.ITEM_STACK, input);
            current.getRecipesGui().show(List.<IFocus<?>>of(focus));
        } else {
            current.getRecipesGui().showTypes(List.<RecipeType<?>>of(TYPE));
        }
        return true;
    }
}
