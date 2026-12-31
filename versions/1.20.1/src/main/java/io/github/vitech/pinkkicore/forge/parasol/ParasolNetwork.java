package io.github.vitech.pinkkicore.forge.parasol;

import io.github.vitech.pinkkicore.core.ModInfo;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

@Mod.EventBusSubscriber(modid = ModInfo.ID)
public final class ParasolNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ModInfo.ID, "rikka_parasol"), () -> "1", "1"::equals, "1"::equals);
    private record Jump(boolean held) {}
    public record Visual(int entity, boolean held, int bloomTicks) {}
    private static Consumer<Visual> receive = visual -> {};

    private ParasolNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(Jump.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((msg, buf) -> buf.writeBoolean(msg.held()))
            .decoder(buf -> new Jump(buf.readBoolean()))
            .consumerMainThread((msg, ctx) -> input(ctx.get().getSender(), msg.held())).add();
        CHANNEL.messageBuilder(Visual.class, 1, NetworkDirection.PLAY_TO_CLIENT)
            .encoder((msg, buf) -> buf.writeVarInt(msg.entity()).writeBoolean(msg.held()).writeByte(msg.bloomTicks()))
            .decoder(buf -> new Visual(buf.readVarInt(), buf.readBoolean(), buf.readUnsignedByte()))
            .consumerMainThread((msg, ctx) -> receive.accept(msg)).add();
    }

    public static void onVisual(Consumer<Visual> handler) { receive = handler; }

    public static void jump(Player player, boolean held) {
        var input = ParasolState.of(player);
        if (input.holdingJump == held) return;
        input.holdingJump = held;
        CHANNEL.sendToServer(new Jump(held));
    }

    public static void input(ServerPlayer player, boolean held) {
        if (player == null || held && (!player.isAlive() || Parasol.tier(player) != 1)) return;
        var input = ParasolState.of(player);
        if (input.holdingJump == held) return;
        input.holdingJump = held;
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), new Visual(player.getId(), held, 0));
    }

    static void bloom(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player), new Visual(player.getId(), false, 30));
    }

    @SubscribeEvent public static void track(PlayerEvent.StartTracking event) {
        if (!(event.getTarget() instanceof ServerPlayer player) || !(event.getEntity() instanceof ServerPlayer observer)) return;
        boolean held = ParasolState.of(player).holdingJump;
        int ticks = Parasol.bloomTicks(player);
        if (held || ticks > 0)
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> observer), new Visual(player.getId(), held, ticks));
    }
}
