package com.kaifengcrt.exnihilosatellitium.compat.jei;

import com.kaifengcrt.exnihilosatellitium.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** JEI page for one compressor rule: four inputs -> one result. */
public final class CompressRecipeCategory extends AbstractRecipeCategory<CompressRecipe> {

    private static final int WIDTH = 86;
    private static final int HEIGHT = 26;
    private static final int SLOT_Y = 4;
    private static final int INPUT_X = 4;
    private static final int ARROW_X = 30;
    private static final int OUTPUT_X = 64;

    private final IGuiHelper guiHelper;

    public CompressRecipeCategory(final IGuiHelper guiHelper) {
        super(CompressJeiPlugin.TYPE,
                Component.translatable("jei.exnihilosatellitium.compress"),
                guiHelper.createDrawableItemStack(new ItemStack(ModItems.ELECTRIC_COMPRESSOR.get())),
                WIDTH, HEIGHT);
        this.guiHelper = guiHelper;
    }

    @Override
    public void setRecipe(final IRecipeLayoutBuilder builder, final CompressRecipe recipe,
                          final IFocusGroup focuses) {
        builder.addInputSlot(INPUT_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(recipe.input(), 4))
                .addRichTooltipCallback((view, tooltip) -> tooltip.add(
                        Component.translatable("jei.exnihilosatellitium.compress.hint")));

        builder.addOutputSlot(OUTPUT_X, SLOT_Y)
                .setStandardSlotBackground()
                .addItemStack(new ItemStack(recipe.result()));
    }

    @Override
    public void draw(final CompressRecipe recipe, final IRecipeSlotsView slotsView,
                     final GuiGraphics graphics, final double mouseX, final double mouseY) {
        final IDrawable arrow = this.guiHelper.getRecipeArrow();
        arrow.draw(graphics, ARROW_X, 5);
    }
}
