package io.github.vitech.pinkkicore.neoforge.garrison;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Read-only snapshot. Vanilla menu data synchronizes eight bounded counts to the viewer. */
public final class TerminalMenu extends AbstractContainerMenu {
    private final SimpleContainerData counts = new SimpleContainerData(Covenant.values().length);

    public TerminalMenu(int id, ItemStack terminal) {
        super(GarrisonContent.MENU.get(), id);
        for (var covenant : Covenant.values()) counts.set(covenant.ordinal(), covenant.layers(terminal));
        addDataSlots(counts);
    }

    public int layers(Covenant covenant) { return counts.get(covenant.ordinal()); }
    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) { return player.isAlive(); }
}
