package io.github.vitech.pinkkicore.neoforge.compressor;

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

/** Ingredients are matched one stack at a time and accumulated inside the machine. */
public final class CompressionRecipe implements Recipe<MachineInput> {
    public static final int BATCH_SIZE = 1000;
    private final Ingredient input;
    private final ItemStack result;
    private final int inputCount;
    public CompressionRecipe(Ingredient input, int inputCount, ItemStack result) {
        if (input.isEmpty() || inputCount != BATCH_SIZE || result.isEmpty() || result.getCount() != 1)
            throw new IllegalArgumentException("Compression requires 1000 inputs and one output");
        this.input=input; this.inputCount=inputCount; this.result=result.copy();
    }
    @Override public boolean matches(MachineInput container, Level level) {
        return input.test(container.getItem(0));
    }
    public int inputCount() { return inputCount; }
    @Override public ItemStack assemble(MachineInput container, HolderLookup.Provider registries) { return result.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registries) { return result.copy(); }
    @Override public NonNullList<Ingredient> getIngredients() { return NonNullList.of(Ingredient.EMPTY, input); }
    @Override public boolean canCraftInDimensions(int width, int height) { return true; }
    @Override public boolean isSpecial() { return true; }
    @Override public ItemStack getToastSymbol() { return new ItemStack(CompressorContent.ITEM.get()); }
    @Override public RecipeSerializer<?> getSerializer() { return CompressorContent.SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return CompressorContent.RECIPE.get(); }

    public static final class Serializer implements RecipeSerializer<CompressionRecipe> {
        private static final MapCodec<CompressionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(r -> r.input),
            Codec.INT.fieldOf("input_count").forGetter(r -> r.inputCount),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.result)
        ).apply(instance, CompressionRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, CompressionRecipe> STREAM = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.input,
            ByteBufCodecs.VAR_INT, r -> r.inputCount,
            ItemStack.STREAM_CODEC, r -> r.result,
            CompressionRecipe::new);
        @Override public MapCodec<CompressionRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, CompressionRecipe> streamCodec() { return STREAM; }
    }
}
