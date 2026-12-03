package io.github.vitech.pinkkicore.forge.compat.curios;

import io.github.vitech.pinkkicore.forge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.forge.galgame.GalgameAccessories;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio.DropRule;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

final class FiveCursesRing implements ICurioItem {
    private static final String GRANTED = "pinkkicore:five_curses_ring_granted";

    static void register() {
        CuriosApi.registerCurio(ModItems.RING_OF_FIVE_CURSES.get(), new FiveCursesRing());
        var bus = MinecraftForge.EVENT_BUS;
        bus.addListener(EventPriority.LOW, FiveCursesRing::onLogin);
        bus.addListener(FiveCursesRing::onPlayerTick);
        bus.addListener(EventPriority.LOWEST, FiveCursesRing::onChat);
    }

    @Override
    public boolean canEquip(SlotContext context, ItemStack stack) {
        return !context.cosmetic() && GalgameAccessories.SLOT.equals(context.identifier());
    }

    @Override
    public boolean canUnequip(SlotContext context, ItemStack stack) {
        return false;
    }

    @Override
    public DropRule getDropRule(SlotContext context, DamageSource source, int looting, boolean recentlyHit, ItemStack stack) {
        return DropRule.ALWAYS_KEEP;
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) grantIfNeeded(player);
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player
                && player.tickCount % 20 == 0 && player.isAlive()) {
            grantIfNeeded(player);
        }
    }

    private static void grantIfNeeded(ServerPlayer player) {
        if (player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(GRANTED)) return;
        CuriosApi.getCuriosInventory(player).resolve()
            .flatMap(handler -> handler.getStacksHandler(GalgameAccessories.SLOT))
            .ifPresent(handler -> {
                var slots = handler.getStacks();
                if (findRing(slots) >= 0 || equip(player, slots)) markGranted(player);
            });
    }

    private static void markGranted(ServerPlayer player) {
        CompoundTag root = player.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putBoolean(GRANTED, true);
        root.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    private static int findRing(IDynamicStackHandler slots) {
        for (int i = 0; i < slots.getSlots(); i++) {
            if (slots.getStackInSlot(i).is(ModItems.RING_OF_FIVE_CURSES.get())) return i;
        }
        return -1;
    }

    private static boolean equip(ServerPlayer player, IDynamicStackHandler slots) {
        ItemStack ring = new ItemStack(ModItems.RING_OF_FIVE_CURSES.get());
        for (int i = 0; i < slots.getSlots(); i++) {
            if (slots.getStackInSlot(i).isEmpty() && slots.insertItem(i, ring, false).isEmpty()) return true;
        }

        var inventory = player.getInventory();
        var backpack = new RangedWrapper(new InvWrapper(inventory), 0, inventory.items.size());
        for (int i = 0; i < slots.getSlots(); i++) {
            ItemStack old = slots.getStackInSlot(i);
            if (old.isEmpty() || !slots.isItemValid(i, ring)
                    || !ItemHandlerHelper.insertItemStacked(backpack, old, true).isEmpty()) continue;
            ItemStack removed = slots.extractItem(i, old.getCount(), false);
            if (removed.isEmpty()) continue;
            if (!slots.getStackInSlot(i).isEmpty()) {
                // A handler may cap one extraction. Keep the entire original stack in place.
                slots.setStackInSlot(i, old);
                continue;
            }
            ItemStack remainder = ItemHandlerHelper.insertItemStacked(backpack, removed, false);
            if (!remainder.isEmpty()) {
                slots.setStackInSlot(i, remainder);
                continue;
            }
            slots.setStackInSlot(i, ring);
            return true;
        }
        return false;
    }

    private static void onChat(ServerChatEvent event) {
        if (!"呜呜呜".equals(event.getRawText())) return;
        ServerPlayer player = event.getPlayer();
        // Forge decorates submitted chat asynchronously. Curios and player NBT belong to the server thread.
        player.server.execute(() -> {
            if (player.isRemoved()) return;
            CuriosApi.getCuriosInventory(player).resolve()
                .flatMap(handler -> handler.getStacksHandler(GalgameAccessories.SLOT))
                .ifPresent(handler -> {
                    var slots = handler.getStacks();
                    int index = findRing(slots);
                    if (index >= 0) {
                        slots.setStackInSlot(index, ItemStack.EMPTY);
                        markGranted(player);
                        PinkkiTriggers.RING_DESTROYED.trigger(player);
                    }
                });
        });
    }
}
