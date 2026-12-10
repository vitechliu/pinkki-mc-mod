package io.github.vitech.pinkkicore.forge.sunseed;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record SunRecipe(ResourceLocation id, Ingredient cardinal, Ingredient diagonal, ItemStack output) implements Recipe<SimpleContainer> {
    @Override public boolean matches(SimpleContainer inputs, Level level) {
        if (inputs.getContainerSize() != 8) return false;
        for (int i = 0; i < 8; i++) {
            if (!(i % 2 == 0 ? cardinal : diagonal).test(inputs.getItem(i))) return false;
        }
        return true;
    }
    @Override public ItemStack assemble(SimpleContainer inputs, RegistryAccess registry) { return output.copy(); }
    @Override public ItemStack getResultItem(RegistryAccess registry) { return output.copy(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeType<?> getType() { return Sunseed.RITUAL.get(); }
    @Override public RecipeSerializer<?> getSerializer() { return Sunseed.SERIALIZER.get(); }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return width >= 5 && height >= 5; }
    public static final class Serializer implements RecipeSerializer<SunRecipe> {
        @Override public SunRecipe fromJson(ResourceLocation id, JsonObject data) {
            return new SunRecipe(id, Ingredient.fromJson(data.get("cardinal")), Ingredient.fromJson(data.get("diagonal")),
                ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(data, "result")));
        }
        @Override public SunRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new SunRecipe(id, Ingredient.fromNetwork(buf), Ingredient.fromNetwork(buf), buf.readItem());
        }
        @Override public void toNetwork(FriendlyByteBuf buf, SunRecipe recipe) {
            recipe.cardinal.toNetwork(buf); recipe.diagonal.toNetwork(buf); buf.writeItem(recipe.output);
        }
    }
}
