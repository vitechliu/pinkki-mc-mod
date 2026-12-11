package io.github.vitech.pinkkicore.forge.garrison;

import io.github.vitech.pinkkicore.core.ModInfo;
import java.util.EnumMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class GarrisonContent {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ModInfo.ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, ModInfo.ID);
    public static final RegistryObject<Item> TERMINAL = ITEMS.register("garrison_terminal", GarrisonTerminal::new);
    public static final RegistryObject<MenuType<TerminalMenu>> MENU = MENUS.register("garrison_terminal",
        () -> new MenuType<>((id, inventory) -> new TerminalMenu(id, net.minecraft.world.item.ItemStack.EMPTY), FeatureFlags.DEFAULT_FLAGS));
    private static final EnumMap<Covenant, RegistryObject<Item>> COVENANTS = new EnumMap<>(Covenant.class);
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ModInfo.ID, "garrison_terminal"), () -> "1", "1"::equals, "1"::equals);

    private GarrisonContent() {}

    public static void register(IEventBus bus) {
        for (var covenant : Covenant.values()) {
            COVENANTS.put(covenant, ITEMS.register(covenant.id + "_covenant", () -> new CovenantItem(covenant)));
        }
        ITEMS.register(bus);
        MENUS.register(bus);
        bus.addListener(GarrisonContent::creative);
        CHANNEL.messageBuilder(OpenTerminal.class, 0, NetworkDirection.PLAY_TO_SERVER)
            .encoder((message, buffer) -> {}).decoder(buffer -> new OpenTerminal())
            .consumerMainThread((message, context) -> {
                var player = context.get().getSender();
                if (player != null) GarrisonTerminal.openPreferred(player);
            }).add();
    }

    private record OpenTerminal() {}

    public static void requestOpen() { CHANNEL.sendToServer(new OpenTerminal()); }
    public static Item item(Covenant covenant) { return COVENANTS.get(covenant).get(); }

    private static void creative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(TERMINAL);
            COVENANTS.values().forEach(item -> event.accept(item.get()));
        }
    }
}
