package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.neoforge.sunseed.*;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.*;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class SunavalonCategory implements IRecipeCategory<SunRecipe> {
    static final RecipeType<SunRecipe> TYPE = RecipeType.create("pinkkicore","sunavalon",SunRecipe.class);
    private final IDrawable background, icon, slot;
    SunavalonCategory(IGuiHelper gui) {
        background = gui.createBlankDrawable(138, 96);
        icon = gui.createDrawableItemStack(new ItemStack(Sunseed.SHRINE.get()));
        slot = gui.getSlotDrawable();
    }
    @Override public RecipeType<SunRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.pinkkicore.sunavalon"); }
    @Override public IDrawable getIcon() { return icon; }
    @Override public IDrawable getBackground() { return background; }
    @Override public void setRecipe(IRecipeLayoutBuilder layout, SunRecipe recipe, IFocusGroup focus) {
        for (int i = 0; i < 8; i++) {
            int[] offset = RitualStand.RING[i];
            layout.addSlot(RecipeIngredientRole.INPUT, 40 + 18*offset[0], 40 + 18*offset[1])
                .setBackground(slot,-1,-1).addIngredients(i % 2 == 0 ? recipe.cardinal() : recipe.diagonal());
        }
        layout.addSlot(RecipeIngredientRole.CATALYST,40,40).addItemStack(new ItemStack(Sunseed.SHRINE.get()));
        layout.addSlot(RecipeIngredientRole.OUTPUT,112,40).setBackground(slot,-1,-1).addItemStack(recipe.output());
    }
}
