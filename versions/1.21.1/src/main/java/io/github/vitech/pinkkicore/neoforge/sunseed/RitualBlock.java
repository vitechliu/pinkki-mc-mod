package io.github.vitech.pinkkicore.neoforge.sunseed;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

public final class RitualBlock extends BaseEntityBlock {
    @Override protected com.mojang.serialization.MapCodec<RitualBlock> codec() { return com.mojang.serialization.MapCodec.unit(this); }
    private final boolean shrine;
    public RitualBlock(boolean shrine) {
        super(Properties.ofFullCopy(shrine ? Blocks.AMETHYST_BLOCK : Blocks.OAK_PLANKS).noOcclusion());
        this.shrine = shrine;
    }
    @Override public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shrine ? Shapes.block() : Block.box(4, 0, 4, 12, 16, 12);
    }
    @Override public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new RitualStand(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        return shrine && !world.isClientSide ? createTickerHelper(type, Sunseed.STAND.get(),
            (level, pos, block, stand) -> stand.advance((ServerLevel) level)) : null;
    }
    @Override public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if ((shrine && !player.getMainHandItem().isEmpty())) return InteractionResult.PASS;
        if (level.getBlockEntity(pos) instanceof RitualStand stand && level instanceof ServerLevel server) stand.use(server, player, shrine);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!state.is(next.getBlock()) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof RitualStand stand) {
            stand.removed(server);
        }
        super.onRemove(state, level, pos, next, moving);
    }
}
