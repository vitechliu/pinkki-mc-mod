package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.niumo.NiumoRecipe;
import io.github.vitech.pinkkicore.neoforge.niumo.NiumoTable;
import java.util.Arrays;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class NiumoTableCategory implements IRecipeCategory<NiumoRecipe> {
    static final RecipeType<NiumoRecipe> TYPE = RecipeType.create(ModInfo.ID, "niumo_table", NiumoRecipe.class);
    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable slot;

    NiumoTableCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(108, 32);
        icon = helper.createDrawableItemStack(new ItemStack(NiumoTable.ITEM.get()));
        slot = helper.getSlotDrawable();
    }

    @Override public RecipeType<NiumoRecipe> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return NiumoTable.BLOCK.get().getName(); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, NiumoRecipe recipe, IFocusGroup focuses) {
        var inputs = Arrays.stream(recipe.getIngredients().get(0).getItems())
            .map(stack -> stack.copyWithCount(recipe.inputCount())).toList();
        builder.addSlot(RecipeIngredientRole.INPUT, 12, 8).setBackground(slot, -1, -1).addItemStacks(inputs);
        builder.addSlot(RecipeIngredientRole.OUTPUT, 80, 8).setBackground(slot, -1, -1)
            .addItemStack(recipe.getResultItem(RegistryAccess.EMPTY));
    }

    @Override public void draw(NiumoRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(Minecraft.getInstance().font, "→", 54, 12, 0xFF604032);
    }
}
