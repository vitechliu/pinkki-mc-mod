package io.github.vitech.pinkkicore.forge.compat.create;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import io.github.vitech.pinkkicore.forge.niumo.NiumoRecipe;
import io.github.vitech.pinkkicore.forge.niumo.NiumoTable;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Loaded only by Create. The fan supplies timing, transport and particle movement. */
public final class NiumoFan implements FanProcessingType {
    @Override public boolean isValidAt(Level level, BlockPos pos) {
        var state = level.getBlockState(pos);
        return state.is(NiumoTable.BLOCK.get())
            || (NiumoCreate.connected() && state.is(NiumoCreate.CATALYST.get()));
    }

    private NiumoRecipe find(ItemStack stack, Level level) {
        var recipe = level.getRecipeManager().getRecipeFor(NiumoTable.RECIPE.get(), new SimpleContainer(stack), level)
            .orElse(null);
        // Beef and steak are themselves members of the input tags.
        return recipe != null && !ItemStack.isSameItemSameTags(stack, recipe.getResultItem(level.registryAccess()))
            ? recipe : null;
    }

    @Override public boolean canProcess(ItemStack stack, Level level) { return find(stack, level) != null; }

    @Override public List<ItemStack> process(ItemStack stack, Level level) {
        var recipe = find(stack, level);
        if (recipe == null) return null;
        var product = recipe.assemble(new SimpleContainer(stack), level.registryAccess());
        int total = stack.getCount() / recipe.inputCount() * product.getCount();
        var outputs = new ArrayList<ItemStack>(); // Create removes the first entry for loose items.
        while (total > 0) {
            int batch = Math.min(total, product.getMaxStackSize());
            outputs.add(product.copyWithCount(batch));
            total -= batch;
        }
        int remainder = stack.getCount() % recipe.inputCount();
        if (remainder != 0) outputs.add(stack.copyWithCount(remainder));
        return outputs;
    }

    @Override public int getPriority() { return 500; }
    @Override public void spawnProcessingParticles(Level level, Vec3 pos) {}
    @Override public void affectEntity(Entity entity, Level level) {}
    @Override public void morphAirFlow(AirFlowParticleAccess particle, RandomSource random) {
        particle.setColor(0xb53938);
        particle.setAlpha(0.55F);
    }
}
