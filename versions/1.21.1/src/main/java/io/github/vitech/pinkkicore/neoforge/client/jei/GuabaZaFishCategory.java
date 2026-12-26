package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.item.GuabaFishDrops;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class GuabaZaFishCategory implements IRecipeCategory<GuabaZaFishCategory.Throw> {
    public enum Throw { INSTANCE }
    public static final RecipeType<Throw> TYPE = RecipeType.create(ModInfo.ID, "throw_guaba_za_fish", Throw.class);
    private final IDrawable background, icon, slot;

    public GuabaZaFishCategory(IGuiHelper helper) {
        background = helper.createBlankDrawable(166, 86);
        icon = helper.createDrawableItemStack(new ItemStack(ModItems.GUABA_ZA_FISH.get()));
        slot = helper.getSlotDrawable();
    }

    @Override public RecipeType<Throw> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.pinkkicore.throw_guaba_za_fish.title"); }
    @Override public IDrawable getBackground() { return background; }
    @Override public IDrawable getIcon() { return icon; }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Throw recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 3, 7).setBackground(slot, -1, -1)
            .addItemStack(new ItemStack(ModItems.GUABA_ZA_FISH.get()));
        for (int i = 0; i < GuabaFishDrops.POOL.size(); i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 6 + 23 * i, 45).setBackground(slot, -1, -1)
                .addItemStack(new ItemStack(GuabaFishDrops.POOL.get(i).item().get()));
        }
    }

    @Override public void draw(Throw recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;
        graphics.drawWordWrap(font, Component.translatable("jei.pinkkicore.throw_guaba_za_fish.rolls"), 29, 4, 135, 0xFF444444);
        for (int i = 0; i < GuabaFishDrops.POOL.size(); i++) {
            String percent = GuabaFishDrops.POOL.get(i).percent() + "%";
            graphics.drawString(font, percent, 14 + i * 23 - font.width(percent) / 2, 68, 0xFF444444, false);
        }
    }
}
