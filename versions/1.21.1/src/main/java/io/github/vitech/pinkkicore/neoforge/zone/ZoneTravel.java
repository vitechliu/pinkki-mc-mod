package io.github.vitech.pinkkicore.neoforge.zone;

import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

public final class ZoneTravel {
    public static final int GROUND = 50;
    private static final String ENTRY_Y = "pinkkicore.zone_entry_y";
    private static boolean safe(ServerLevel level, BlockPos feet, ServerPlayer player) {
        var floor = feet.below();
        if (!level.getWorldBorder().isWithinBounds(feet)
            || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP))
            return false;
        if (!level.getFluidState(feet).isEmpty() || !level.getFluidState(feet.above()).isEmpty())
            return false;
        for (var pos : new BlockPos[] {floor, feet, feet.above()}) {
            var state = level.getBlockState(pos);
            if (state.is(Blocks.MAGMA_BLOCK) || state.is(Blocks.CACTUS) || state.is(Blocks.CAMPFIRE)
                || state.is(Blocks.SOUL_CAMPFIRE) || state.is(Blocks.POWDER_SNOW)
                || state.is(net.minecraft.tags.BlockTags.FIRE) || state.is(Blocks.SWEET_BERRY_BUSH))
                return false;
        }
        return level.noCollision(player,
            new AABB(feet.getX() + 0.2, feet.getY(), feet.getZ() + 0.2, feet.getX() + 0.8, feet.getY() + 1.8,
                feet.getZ() + 0.8));
    }
    static BlockPos landing(ServerLevel level, ServerPlayer player, int preferred) {
        int x = player.getBlockX(), z = player.getBlockZ(), min = level.getMinBuildHeight() + 1,
            max = level.getMaxBuildHeight() - 2;
        var center = new BlockPos(x, net.minecraft.util.Mth.clamp(preferred, min, max), z);
        if (!level.getWorldBorder().isWithinBounds(center))
            return null;
        for (int delta = 0; delta <= max - min; delta++) {
            var up = center.above(delta);
            if (up.getY() <= max && safe(level, up, player))
                return up;
            var down = center.below(delta);
            if (delta > 0 && down.getY() >= min && safe(level, down, player))
                return down;
        }
        // Select clear space before placing anything. Existing buildings stay intact.
        for (int offset = 0; offset <= max - min; offset++) {
            // Prefer clear space above the intended layer, then look below it as well.
            int y = center.getY() + offset;
            if (y > max)
                y = min + (offset - (max - center.getY()) - 1);
            var feet = new BlockPos(x, y, z);
            if (!level.isEmptyBlock(feet) || !level.isEmptyBlock(feet.above())
                || !level.getBlockState(feet.below()).canBeReplaced())
                continue;
            for (var p : BlockPos.betweenClosed(feet.offset(-1, -1, -1), feet.offset(1, -1, 1))) {
                if (level.getWorldBorder().isWithinBounds(p) && level.getBlockState(p).canBeReplaced())
                    level.setBlockAndUpdate(p, Zone.FRAGMENT.get().defaultBlockState());
            }
            return safe(level, feet, player) ? feet : null;
        }
        return null;
    }
    private static boolean travel(ServerPlayer player, boolean entering) {
        ServerLevel dest = player.server.getLevel(entering ? Zone.LEVEL : Level.OVERWORLD);
        if (dest == null)
            return false;
        var persistent = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        dest.getChunkAt(player.blockPosition());
        int y = entering ? GROUND
            : persistent.contains(ENTRY_Y)
            ? persistent.getInt(ENTRY_Y)
            : dest.getHeight(Heightmap.Types.MOTION_BLOCKING, player.getBlockX(), player.getBlockZ());
        var feet = landing(dest, player, y);
        if (feet == null)
            return false;
        int entry = player.getBlockY();
        player.teleportTo(dest, feet.getX() + 0.5, feet.getY(), feet.getZ() + 0.5, player.getYRot(), player.getXRot());
        if (player.level() != dest)
            return false;
        player.fallDistance = 0;
        player.setDeltaMovement(0, 0, 0);
        if (entering) {
            persistent.putInt(ENTRY_Y, entry);
            var card = new ItemStack(Zone.EXIT.get());
            if (!player.getInventory().add(card)) {
                var drop = new net.minecraft.world.entity.item.ItemEntity(
                    dest, player.getX(), player.getY() + 0.1, player.getZ(), card);
                drop.setDeltaMovement(0, 0, 0);
                dest.addFreshEntity(drop);
            }
        } else
            persistent.remove(ENTRY_Y);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persistent);
        return true;
    }
    public static class ExitItem extends Item {
        ExitItem() {
            super(new Properties());
        }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            var stack = player.getItemInHand(hand);
            if (level.dimension() != Zone.LEVEL)
                return InteractionResultHolder.pass(stack);
            if (player instanceof ServerPlayer sp) {
                if (!travel(sp, false))
                    return InteractionResultHolder.fail(stack);
                stack.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }
    public static class PictureItem extends Item {
        PictureItem() {
            super(new Properties());
        }
        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            var side = ctx.getClickedFace();
            var level = ctx.getLevel();
            var pos = ctx.getClickedPos().relative(side);
            if (side.getAxis() == Direction.Axis.Y || ctx.getPlayer() == null
                || !ctx.getPlayer().mayUseItemAt(pos, side, ctx.getItemInHand()))
                return InteractionResult.FAIL;
            var frame = new Picture(Zone.FRAME.get(), level);
            frame.anchor(pos);
            frame.setVariant(
                level.registryAccess().registryOrThrow(Registries.PAINTING_VARIANT).getHolder(net.minecraft.resources.ResourceLocation.parse("pinkkicore:ecole_de_zone")).orElseThrow());
            frame.orient(side);
            if (!frame.survives())
                return InteractionResult.FAIL;
            if (!level.isClientSide && level.addFreshEntity(frame)) {
                frame.playPlacementSound();
                if (!ctx.getPlayer().getAbilities().instabuild)
                    ctx.getItemInHand().shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
    }
    public static class Picture extends Painting {
        public Picture(EntityType<? extends Painting> type, Level level) {
            super(type, level);
        }
        void orient(Direction facing) {
            setDirection(facing);
        }
        void anchor(BlockPos anchor) {
            this.pos = anchor;
        }
        @Override
        public InteractionResult interact(Player player, InteractionHand hand) {
            if (level().dimension() != Level.OVERWORLD)
                return InteractionResult.PASS;
            if (player instanceof ServerPlayer sp && !travel(sp, true))
                return InteractionResult.FAIL;
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        @Override
        public void dropItem(Entity attacker) {
            if (!level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))
                return;
            playSound(SoundEvents.PAINTING_BREAK, 1, 1);
            if (!(attacker instanceof Player p && p.getAbilities().instabuild))
                spawnAtLocation(new ItemStack(Zone.PICTURE.get()), 0);
        }
        @Override
        public ItemStack getPickResult() {
            return new ItemStack(Zone.PICTURE.get());
        }
    }
    private ZoneTravel() {}
}
