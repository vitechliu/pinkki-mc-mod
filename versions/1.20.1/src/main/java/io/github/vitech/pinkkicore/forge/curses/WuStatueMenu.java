package io.github.vitech.pinkkicore.forge.curses;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** No shared inventory. Each open menu publishes only this viewer's live counts. */
public final class WuStatueMenu extends AbstractContainerMenu {
    public static final int ENABLE_NIGHT = 5, DISABLE_NIGHT = 6;
    private static final int FLAGS = 5, WORN = 6;
    private final SimpleContainerData data = new SimpleContainerData(7);
    private final Player viewer;
    private final Level level;
    private final BlockPos pos;

    public WuStatueMenu(int id, Player viewer, BlockPos pos) {
        super(WuStatue.MENU.get(), id);
        this.viewer = viewer;
        this.level = viewer.level();
        this.pos = pos == null ? null : pos.immutable();
        refresh();
        addDataSlots(data);
    }

    public int flags() { return data.get(FLAGS); }
    public boolean wearing() { return data.get(WORN) != 0; }
    public int count(Curse curse) { return data.get(curse.ordinal()); }

    private int available(Curse curse) {
        int count = 0;
        for (var stack : viewer.getInventory().items) if (stack.is(curse.material())) count += stack.getCount();
        return count;
    }

    private void refresh() {
        if (level.isClientSide) return;
        data.set(FLAGS, CurseProgress.flags(viewer));
        data.set(WORN, CurseProgress.wearing(viewer) ? 1 : 0);
        for (var curse : Curse.values()) data.set(curse.ordinal(), available(curse));
    }

    @Override public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
    }

    @Override public boolean stillValid(Player player) {
        return player == viewer && player.isAlive() && player.level() == level && (level.isClientSide ||
            pos != null && player.distanceToSqr(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5) <= 64
                && level.getBlockState(pos).is(WuStatue.BLOCK.get()));
    }

    @Override public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer server) || player.containerMenu != this || !stillValid(player)
            || player.isSpectator() || !CurseProgress.wearing(player)) return false;
        int flags = CurseProgress.flags(player);
        if (button == ENABLE_NIGHT || button == DISABLE_NIGHT) {
            if (!Curse.TERROR.lifted(flags) || CurseProgress.nightEnabled(flags) == (button == ENABLE_NIGHT)) return false;
            flags ^= CurseProgress.NIGHT_OFF;
        } else {
            if (button < 0 || button >= Curse.values().length) return false;
            var curse = Curse.values()[button];
            if (curse.lifted(flags) || available(curse) < Curse.COST) return false;
            int due = Curse.COST;
            for (var stack : player.getInventory().items) {
                if (!stack.is(curse.material())) continue;
                int take = Math.min(due, stack.getCount());
                stack.shrink(take);
                due -= take;
                if (due == 0) break;
            }
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastFullState();
            flags |= curse.bit;
        }
        CurseProgress.set(server, flags);
        broadcastChanges();
        return true;
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
