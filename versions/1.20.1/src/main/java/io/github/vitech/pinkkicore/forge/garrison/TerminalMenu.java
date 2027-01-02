package io.github.vitech.pinkkicore.forge.garrison;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

public final class TerminalMenu extends AbstractContainerMenu {
    private static final Covenant[] ALL = Covenant.values();
    // Signed counts distinguish inactive stacks from active ones in one vanilla data slot.
    private final SimpleContainerData counts = new SimpleContainerData(ALL.length);
    private final ItemStack terminal;

    public TerminalMenu(int id, ItemStack terminal) {
        super(GarrisonContent.MENU.get(), id);
        this.terminal = terminal;
        refresh();
        addDataSlots(counts);
    }

    private void refresh() {
        if (terminal.isEmpty()) return;
        for (var c : ALL) counts.set(c.ordinal(), c.activeLayers(terminal) > 0 ? c.layers(terminal) : -c.layers(terminal));
    }

    public int layers(Covenant c) { return Math.abs(counts.get(c.ordinal())); }
    public boolean active(Covenant c) { return counts.get(c.ordinal()) > 0; }
    public int capacity() { return 3 + layers(Covenant.HARMONY) + (layers(Covenant.FORESIGHT) >= 150 ? 1 : 0); }
    public int used() {
        int total = 0;
        for (var c : ALL) if (!c.passive && active(c)) total++;
        return total;
    }

    @Override public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button >= ALL.length * 2 || player.containerMenu != this || !stillValid(player)) return false;
        var c = ALL[button / 2];
        if (!c.setActive(terminal, button % 2 == 1)) return false;
        player.getInventory().setChanged();
        broadcastChanges();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) {
        if (!player.isAlive() || !terminal.is(GarrisonContent.TERMINAL.get())) return false;
        if (GarrisonTerminal.equipped(player) == terminal || player.getOffhandItem() == terminal) return true;
        for (var stack : player.getInventory().items) if (stack == terminal) return true;
        return false;
    }
}
