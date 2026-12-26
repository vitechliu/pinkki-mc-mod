package io.github.vitech.pinkkicore.neoforge.niumo;

import net.minecraft.core.NonNullList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.HolderLookup;
import io.github.vitech.pinkkicore.neoforge.workbench.MachineInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public final class NiumoRecipe implements Recipe<MachineInput> {
    private final Ingredient input;
    private final ItemStack result;
    private final int inputCount;
    public NiumoRecipe(Ingredient input, int inputCount, ItemStack result) {
        if (input.isEmpty() || inputCount < 1 || inputCount > 64 || result.isEmpty() || result.getCount() > result.getMaxStackSize())
            throw new IllegalArgumentException("Invalid ingredient or stack count");
        this.input=input; this.inputCount=inputCount; this.result=result.copy();
    }
    @Override public boolean matches(MachineInput container, Level level) {
        return input.test(container.getItem(0)) && container.getItem(0).getCount() >= inputCount;
    }
    public int inputCount() { return inputCount; }
    @Override public ItemStack assemble(MachineInput container, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, input); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public boolean isSpecial() { return true; }
    @Override public ItemStack getToastSymbol() { return new ItemStack(NiumoTable.ITEM.get()); }
    @Override public RecipeSerializer<?> getSerializer() { return NiumoTable.SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return NiumoTable.RECIPE.get(); }

    public static final class Serializer implements RecipeSerializer<NiumoRecipe> {
        private static final MapCodec<NiumoRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(r -> r.input),
            Codec.INT.optionalFieldOf("input_count", 1).forGetter(r -> r.inputCount),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result)
        ).apply(instance, NiumoRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, NiumoRecipe> STREAM = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.input,
            ByteBufCodecs.VAR_INT, r -> r.inputCount,
            ItemStack.STREAM_CODEC, r -> r.result,
            NiumoRecipe::new);
        @Override public MapCodec<NiumoRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, NiumoRecipe> streamCodec() { return STREAM; }
    }
}
