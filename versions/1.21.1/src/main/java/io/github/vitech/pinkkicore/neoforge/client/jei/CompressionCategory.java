package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.compressor.CompressionRecipe;
import io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent;
import net.minecraft.core.RegistryAccess;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class CompressionCategory implements IRecipeCategory<CompressionRecipe> {
    static final RecipeType<CompressionRecipe> TYPE = RecipeType.create(ModInfo.ID, "guaba_compression", CompressionRecipe.class);
    private final IDrawable background, icon, slot;

    CompressionCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(110, 38);
        icon = helper.createDrawableItemStack(new ItemStack(CompressorContent.ITEM.get()));
        slot = helper.getSlotDrawable();
    }
    @Override public RecipeType<CompressionRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return CompressorContent.BLOCK.get().getName(); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public void setRecipe(IRecipeLayoutBuilder builder, CompressionRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 4).setBackground(slot, -1, -1).addIngredients(recipe.getIngredients().get(0));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 4).setBackground(slot, -1, -1).addItemStack(recipe.getResultItem(RegistryAccess.EMPTY));
    }
    @Override public void draw(CompressionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(Minecraft.getInstance().font, "→", 55, 8, 0xFF665060);
        graphics.drawCenteredString(Minecraft.getInstance().font, "×" + recipe.inputCount(), 20, 26, 0xFF665060);
    }
}
