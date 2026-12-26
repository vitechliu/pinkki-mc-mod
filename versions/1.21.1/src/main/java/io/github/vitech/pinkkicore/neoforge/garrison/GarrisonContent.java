package io.github.vitech.pinkkicore.neoforge.garrison;

import net.minecraft.core.registries.Registries;
import java.util.function.Supplier;
import io.github.vitech.pinkkicore.core.ModInfo;
import java.util.EnumMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class GarrisonContent {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, ModInfo.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ModInfo.ID);
    public static final Supplier<Item> TERMINAL = ITEMS.register("garrison_terminal", GarrisonTerminal::new);
    public static final Supplier<MenuType<TerminalMenu>> MENU = MENUS.register("garrison_terminal",
        () -> new MenuType<>((id, inventory) -> new TerminalMenu(id, net.minecraft.world.item.ItemStack.EMPTY), FeatureFlags.DEFAULT_FLAGS));
    private static final EnumMap<Covenant, Supplier<Item>> COVENANTS = new EnumMap<>(Covenant.class);

    private GarrisonContent() {}

    public static void register(IEventBus bus) {
        for (var covenant : Covenant.values()) {
            COVENANTS.put(covenant, ITEMS.register(covenant.id + "_covenant", () -> new CovenantItem(covenant)));
        }
        ITEMS.register(bus);
        MENUS.register(bus);
        bus.addListener(GarrisonContent::creative);
        bus.addListener(GarrisonContent::payloads);
    }

    private static void payloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(OpenTerminal.TYPE, net.minecraft.network.codec.StreamCodec.unit(new OpenTerminal()),
            (message, context) -> GarrisonTerminal.openPreferred((net.minecraft.server.level.ServerPlayer) context.player()));
    }

    private record OpenTerminal() implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        static final Type<OpenTerminal> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "garrison_terminal"));
        @Override public Type<OpenTerminal> type() { return TYPE; }
    }

    public static void requestOpen() { net.neoforged.neoforge.network.PacketDistributor.sendToServer(new OpenTerminal()); }
    public static Item item(Covenant covenant) { return COVENANTS.get(covenant).get(); }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(TERMINAL.get());
            COVENANTS.values().forEach(item -> event.accept(item.get()));
        }
    }
}
