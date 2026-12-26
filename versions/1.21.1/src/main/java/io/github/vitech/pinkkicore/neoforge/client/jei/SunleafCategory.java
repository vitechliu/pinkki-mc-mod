package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed;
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

public final class SunleafCategory implements IRecipeCategory<SunleafCategory.Drop> {
    record Drop(ItemStack leaf, ItemStack output, String chance) {}
    static final RecipeType<Drop> TYPE = RecipeType.create("pinkkicore","sunseed_leaves",Drop.class);
    private final IDrawable background, icon, slot;
    SunleafCategory(IGuiHelper gui) {
        background = gui.createBlankDrawable(100,42);
        icon = gui.createDrawableItemStack(new ItemStack(Sunseed.GUABA.leaves().get()));
        slot = gui.getSlotDrawable();
    }
    @Override public RecipeType<Drop> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.pinkkicore.sunseed_leaves"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public IDrawable getBackground() { return background; }
    @Override public void setRecipe(IRecipeLayoutBuilder layout, Drop drop, IFocusGroup focus) {
        layout.addSlot(RecipeIngredientRole.INPUT,9,4).setBackground(slot,-1,-1).addItemStack(drop.leaf);
        layout.addSlot(RecipeIngredientRole.OUTPUT,74,4).setBackground(slot,-1,-1).addItemStack(drop.output);
    }
    @Override public void draw(Drop drop, IRecipeSlotsView slots, GuiGraphics graphics, double x, double y) {
        graphics.drawString(Minecraft.getInstance().font, "→", 46,8,0x555555,false);
        graphics.drawString(Minecraft.getInstance().font, drop.chance, 71,28,0x555555,false);
    }
}
