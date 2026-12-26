package io.github.vitech.pinkkicore.neoforge.lucky;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

public final class GuabaLuckyBlock extends Block {
    public static final String ID = "guaba_lucky_block";
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, ModInfo.ID);
    public static final Supplier<GuabaLuckyBlock> BLOCK = BLOCKS.register(ID, GuabaLuckyBlock::new);
    public static final Supplier<BlockItem> ITEM = ITEMS.register(ID, () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, ModInfo.ID);
    public static final Supplier<SimpleParticleType> FISH = PARTICLES.register("lucky_fish", () -> new SimpleParticleType(false));

    static { FEATURES.register(ID, LuckyBlockFeature::new); }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FEATURES.register(bus);
        PARTICLES.register(bus);
    }

    private GuabaLuckyBlock() {
        super(Properties.ofFullCopy(Blocks.MELON).strength(0.6F).noLootTable());
    }

    // Forge supplies the tool from before mining here, including its last durability point.
    @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                                        BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        if (level instanceof ServerLevel server) resolve(server, pos, player, tool);
    }

    // Creative mining skips playerDestroy.
    @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                                 boolean willHarvest, FluidState fluid) {
        boolean removed = super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        if (removed && player.isCreative() && level instanceof ServerLevel server) {
            resolve(server, pos, player, player.getMainHandItem());
        }
        return removed;
    }

    private void resolve(ServerLevel level, BlockPos pos, Player player, ItemStack tool) {
        if (tool.getEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH)) > 0) {
            popResource(level, pos, new ItemStack(this));
        } else {
            LuckyOutcome.draw(level.random.nextInt(100)).open(level, pos, player);
        }
    }
}
