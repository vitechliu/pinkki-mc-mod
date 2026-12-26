package io.github.vitech.pinkkicore.neoforge.sunseed;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.HolderLookup;
import io.github.vitech.pinkkicore.neoforge.workbench.MachineInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public record SunRecipe(Ingredient cardinal, Ingredient diagonal, ItemStack output) implements Recipe<MachineInput> {
    @Override public boolean matches(MachineInput inputs, Level level) {
        if (inputs.size() != 8) return false;
        for (int i = 0; i < 8; i++) {
            if (!(i % 2 == 0 ? cardinal : diagonal).test(inputs.getItem(i))) return false;
        }
        return true;
    }
    @Override public ItemStack assemble(MachineInput inputs, HolderLookup.Provider registry) { return output.copy(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider registry) { return output.copy(); }
    @Override public RecipeType<?> getType() { return Sunseed.RITUAL.get(); }
    @Override public RecipeSerializer<?> getSerializer() { return Sunseed.SERIALIZER.get(); }
    @Override public boolean isSpecial() { return true; }
    @Override public boolean canCraftInDimensions(int width, int height) { return width >= 5 && height >= 5; }
    public static final class Serializer implements RecipeSerializer<SunRecipe> {
        private static final MapCodec<SunRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("cardinal").forGetter(r -> r.cardinal),
            Ingredient.CODEC_NONEMPTY.fieldOf("diagonal").forGetter(r -> r.diagonal),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(r -> r.output)
        ).apply(instance, SunRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, SunRecipe> STREAM = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.cardinal,
            Ingredient.CONTENTS_STREAM_CODEC, r -> r.diagonal,
            ItemStack.STREAM_CODEC, r -> r.output,
            SunRecipe::new);
        @Override public MapCodec<SunRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, SunRecipe> streamCodec() { return STREAM; }
    }
}
