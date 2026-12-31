package io.github.vitech.pinkkicore.forge.compat.curios;

import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.parasol.ParasolItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class ParasolSlot implements ICurioItem {
    private static final String SLOT = "rikka_parasol";

    static void register() {
        var slot = new ParasolSlot();
        CuriosApi.registerCurio(ModItems.PARASOL.get(), slot);
        CuriosApi.registerCurio(ModItems.PARASOL_2.get(), slot);
        CuriosApi.registerCurio(ModItems.PARASOL_3.get(), slot);
    }

    @Override public boolean canEquip(SlotContext context, ItemStack stack) {
        // Even external slot modifiers cannot enable a second parasol.
        return SLOT.equals(context.identifier()) && context.index() == 0 && !context.cosmetic()
            && context.entity() instanceof Player;
    }

    public static ItemStack equipped(Player player) {
        var slot = CuriosApi.getCuriosInventory(player).resolve().flatMap(inv -> inv.getStacksHandler(SLOT));
        if (slot.isEmpty() || slot.get().getStacks().getSlots() == 0) return ItemStack.EMPTY;
        var stack = slot.get().getStacks().getStackInSlot(0);
        return stack.getItem() instanceof ParasolItem ? stack : ItemStack.EMPTY;
    }
}
