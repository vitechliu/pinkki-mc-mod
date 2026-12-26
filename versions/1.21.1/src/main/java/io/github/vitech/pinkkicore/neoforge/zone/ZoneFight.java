package io.github.vitech.pinkkicore.neoforge.zone;

import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import java.util.UUID;

@EventBusSubscriber(modid = ModInfo.ID)
public class ZoneFight extends SavedData {
    private UUID boss;
    private UUID encounter;
    private BlockPos position = BlockPos.ZERO;
    private long deadline;
    private boolean night;
    private int absentTicks;
    static ZoneFight get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(ZoneFight::new, (tag, registries) -> ZoneFight.load(tag)), "pinkkicore_zone_encounter");
    }
    private static ZoneFight load(CompoundTag tag) {
        var state = new ZoneFight();
        if (tag.hasUUID("Boss"))
            state.boss = tag.getUUID("Boss");
        state.encounter = tag.hasUUID("Encounter") ? tag.getUUID("Encounter") : state.boss;
        state.position = BlockPos.of(tag.getLong("Position"));
        state.deadline = tag.getLong("Deadline");
        state.night = tag.getBoolean("Night");
        return state;
    }
    @Override
    public CompoundTag save(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        if (encounter != null)
            tag.putUUID("Encounter", encounter);
        if (boss != null)
            tag.putUUID("Boss", boss);
        tag.putLong("Position", position.asLong());
        tag.putLong("Deadline", deadline);
        tag.putBoolean("Night", night);
        return tag;
    }
    boolean owns(UUID id) {
        return id.equals(boss);
    }
    UUID encounterId() {
        return encounter;
    }
    @SubscribeEvent
    public static void loadSummon(EntityJoinLevelEvent event) {
        var data = event.getEntity().getPersistentData();
        if (event.getLevel() instanceof ServerLevel level && data.hasUUID("ZoneSummoner")
            && !data.getUUID("ZoneSummoner").equals(get(level).encounter))
            event.setCanceled(true);
    }
    boolean paused() {
        return deadline != 0;
    }
    private static final java.util.Map<ServerLevel, Boolean> DARK = new java.util.WeakHashMap<>();
    public static boolean isDark(ServerLevel level) {
        return DARK.getOrDefault(level, false);
    }
    void track(ZoneBoss entity) {
        if (!owns(entity.getUUID()) || !position.equals(entity.blockPosition()) || night != (entity.phase() == 3)) {
            if (encounter == null)
                encounter = entity.getUUID();
            boss = entity.getUUID();
            position = entity.blockPosition();
            night = entity.phase() == 3;
            setDirty();
        }
    }
    void end() {
        boss = null;
        encounter = null;
        deadline = 0;
        night = false;
        absentTicks = 0;
        setDirty();
    }
    private void tick(ServerLevel level) {
        DARK.put(level, night);
        if (boss == null)
            return;
        // Keep just the encounter ticking, including while the whole party is in another dimension.
        level.getChunkSource().addRegionTicket(TicketType.POST_TELEPORT, new ChunkPos(position), 3, 0);
        var entity = level.getEntity(boss);
        if (!(entity instanceof ZoneBoss active)) {
            // Entity loading can finish after the first level tick on restart.
            if (level.isPositionEntityTicking(position) && ++absentTicks > 100)
                end();
            return;
        }
        absentTicks = 0;
        track(active);
        boolean present = level.players().stream().anyMatch(
            p -> p.isAlive() && !p.isSpectator() && p.distanceToSqr(active) <= 64 * 64);
        if (present && deadline != 0) {
            deadline = 0;
            setDirty();
        }
        if (!present && deadline == 0) {
            deadline = level.getGameTime() + 3600;
            setDirty();
        }
        if (deadline != 0 && level.getGameTime() >= deadline) {
            active.clearAdds();
            active.discard();
            end();
        }
    }
    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level
            && level.dimension() == Zone.LEVEL)
            get(level).tick(level);
    }
    @SubscribeEvent
    public static void bed(PlayerInteractEvent.RightClickBlock event) {
        var level = event.getLevel();
        var pos = event.getPos();
        var state = level.getBlockState(pos);
        if (level.dimension() != Zone.LEVEL || !(state.getBlock() instanceof BedBlock))
            return;
        if (state.getValue(BedBlock.PART) == BedPart.FOOT)
            pos = pos.relative(state.getValue(BedBlock.FACING));
        if (event.getEntity() instanceof ServerPlayer player)
            player.setRespawnPosition(Zone.LEVEL, pos, player.getYRot(), false, true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
    public static class CallItem extends Item {
        CallItem() {
            super(new Properties());
        }
        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            var stack = player.getItemInHand(hand);
            if (level.dimension() != Zone.LEVEL || level.getDifficulty() == Difficulty.PEACEFUL)
                return InteractionResultHolder.fail(stack);
            if (level instanceof ServerLevel server) {
                var state = get(server);
                if (state.boss != null) {
                    player.displayClientMessage(Component.translatable("message.pinkkicore.zone_occupied"), true);
                    return InteractionResultHolder.fail(stack);
                }
                var entity = Zone.SNAKE.get().create(server);
                if (entity == null)
                    return InteractionResultHolder.fail(stack);
                var direction = Direction.fromYRot(player.getYRot());
                var pos = player.blockPosition().relative(direction, 9);
                server.getChunkAt(pos);
                int y = server.getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ());
                if (y <= server.getMinBuildHeight())
                    return InteractionResultHolder.fail(stack);
                entity.moveTo(pos.getX() + 0.5, y, pos.getZ() + 0.5, player.getYRot() + 180, 0);
                if (!server.noCollision(entity) || !server.addFreshEntity(entity))
                    return InteractionResultHolder.fail(stack);
                state.track(entity);
                if (player instanceof ServerPlayer summoner)
                    PinkkiTriggers.SUMMONED_ZONE_OUROBOROS.trigger(summoner);
                if (!player.getAbilities().instabuild)
                    stack.shrink(1);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }
}
