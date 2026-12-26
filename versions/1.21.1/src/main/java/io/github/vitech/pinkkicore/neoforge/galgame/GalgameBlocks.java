package io.github.vitech.pinkkicore.neoforge.galgame;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class GalgameBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, ModInfo.ID);
    public static final Supplier<Block> SWORD_IN_STONE = BLOCKS.register("sword_in_stone",
        () -> new SwordInStoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).noOcclusion()));
    public static final Supplier<Block> GALGAME_ARCADE = BLOCKS.register("galgame_arcade",
        () -> new GalgameArcadeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2.5F).noOcclusion()));

    private GalgameBlocks() {}

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
