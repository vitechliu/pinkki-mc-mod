package io.github.vitech.pinkkicore.forge.curses;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.compat.curios.FiveCursesRing;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.zone.ZoneCombat;
import java.util.function.IntConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.PlayerChatMessage;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class CurseProgress {
    private static final String KEY = "pinkkicore:wu_ring";
    static final int NIGHT_OFF = 32;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ModInfo.ID, "wu_ring"), () -> "1", "1"::equals, "1"::equals);
    private static IntConsumer receive = flags -> {};
    private record Snapshot(int flags) {}

    private CurseProgress() {}

    static void register() {
        CHANNEL.messageBuilder(Snapshot.class, 0, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((snapshot, buf) -> buf.writeByte(snapshot.flags()))
            .decoder(buf -> new Snapshot(buf.readUnsignedByte()))
            .consumerMainThread((snapshot, context) -> receive.accept(snapshot.flags())).add();
    }

    public static void onClientSync(IntConsumer handler) { receive = handler; }

    static CompoundTag saved(Player player) {
        var root = player.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static int flags(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getInt(KEY);
    }

    public static void set(Player player, int flags) {
        saved(player).putInt(KEY, flags);
        if (player instanceof ServerPlayer server) {
            sync(server);
            RingEffects.tick(server);
        }
    }

    private static void sync(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Snapshot(flags(player)));
    }

    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }
    @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) sync(player);
    }

    public static boolean complete(Player player) { return (flags(player) & Curse.ALL) == Curse.ALL; }
    public static boolean nightEnabled(int flags) { return (flags & NIGHT_OFF) == 0; }
    public static boolean wearing(Player player) { return ZoneCombat.wearing(player, ModItems.WU_RING.get()); }
    public static boolean cursed(Player player, Curse curse) { return !curse.lifted(flags(player)) && wearing(player); }
    public static boolean rewarded(Player player, Curse curse) { return curse.lifted(flags(player)) && wearing(player); }

    /** Only called on the server thread after Forge accepts public chat. Commands never enter here. */
    public static PlayerChatMessage publicChat(ServerPlayer player, PlayerChatMessage input) {
        if (player.isRemoved() || !ModList.get().isLoaded("curios")) return input;
        if ("呜呜呜".equals(input.signedContent())) FiveCursesRing.destroyOriginal(player);
        // Replacing just unsignedContent leaks the original signed body (including hover/report data).
        return cursed(player, Curse.DESPAIR) ? PlayerChatMessage.system("呜呜呜") : input;
    }
}
