package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import io.github.vitech.pinkkicore.neoforge.juicer.InkJuicer;
import io.github.vitech.pinkkicore.neoforge.juicer.JuicerContents;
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
import net.minecraft.world.item.Items;

final class InkJuicerCategory implements IRecipeCategory<InkJuicerCategory.Conversion> {
    enum Conversion { INSTANCE }
    static final RecipeType<Conversion> TYPE = RecipeType.create(ModInfo.ID, InkJuicer.ID, Conversion.class);
    private final IDrawable background, icon, slot;

    InkJuicerCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(110, 38);
        icon = helper.createDrawableItemStack(new ItemStack(InkJuicer.ITEM.get()));
        slot = helper.getSlotDrawable();
    }
    @Override public RecipeType<Conversion> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return InkJuicer.BLOCK.get().getName(); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }
    @Override public void setRecipe(IRecipeLayoutBuilder builder, Conversion recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 4).setBackground(slot, -1, -1).addItemStack(new ItemStack(ModItems.GUABA.get()));
        builder.addSlot(RecipeIngredientRole.OUTPUT, 82, 4).setBackground(slot, -1, -1).addItemStack(new ItemStack(Items.INK_SAC));
    }
    @Override public void draw(Conversion recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(Minecraft.getInstance().font, "→", 55, 8, 0xFF665060);
        Component duration = Component.translatable("jei.pinkkicore.ink_juicer.duration", JuicerContents.PROCESS_TICKS / 20);
        graphics.drawCenteredString(Minecraft.getInstance().font, duration, 55, 26, 0xFF665060);
    }
}
