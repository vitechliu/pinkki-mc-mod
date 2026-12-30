package io.github.vitech.pinkkicore.forge.compat.curios;

import io.github.vitech.pinkkicore.forge.advancement.PinkkiTriggers;
import io.github.vitech.pinkkicore.forge.curses.CurseProgress;
import io.github.vitech.pinkkicore.forge.curses.RingEffects;
import io.github.vitech.pinkkicore.forge.galgame.GalgameAccessories;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio.DropRule;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class FiveCursesRing implements ICurioItem {
    private final boolean original;

    private FiveCursesRing(boolean original) { this.original = original; }

    static void register() {
        CuriosApi.registerCurio(ModItems.RING_OF_FIVE_CURSES.get(), new FiveCursesRing(true));
        CuriosApi.registerCurio(ModItems.WU_RING.get(), new FiveCursesRing(false));
    }

    @Override public boolean canEquip(SlotContext context, ItemStack stack) {
        return !context.cosmetic() && GalgameAccessories.SLOT.equals(context.identifier())
            && (original || context.entity() instanceof Player player && !CurseProgress.wearing(player));
    }

    @Override public boolean canUnequip(SlotContext context, ItemStack stack) {
        return !original && context.entity() instanceof Player player && CurseProgress.complete(player);
    }

    @Override public DropRule getDropRule(SlotContext context, DamageSource source, int looting,
                                          boolean recentlyHit, ItemStack stack) {
        return DropRule.ALWAYS_KEEP;
    }

    @Override public void onUnequip(SlotContext context, ItemStack next, ItemStack stack) {
        if (!original && context.entity() instanceof ServerPlayer player && !CurseProgress.wearing(player))
            RingEffects.remove(player);
    }

    public static void destroyOriginal(ServerPlayer player) {
        CuriosApi.getCuriosInventory(player).resolve()
            .flatMap(handler -> handler.getStacksHandler(GalgameAccessories.SLOT))
            .ifPresent(handler -> {
                var slots = handler.getStacks();
                for (int i = 0; i < slots.getSlots(); i++) {
                    if (slots.getStackInSlot(i).is(ModItems.RING_OF_FIVE_CURSES.get())) {
                        slots.setStackInSlot(i, ItemStack.EMPTY);
                        PinkkiTriggers.RING_DESTROYED.trigger(player);
                        return;
                    }
                }
            });
    }
}
