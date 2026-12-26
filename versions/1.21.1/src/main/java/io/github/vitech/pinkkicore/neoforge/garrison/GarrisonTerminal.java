package io.github.vitech.pinkkicore.neoforge.garrison;

import io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

public final class GarrisonTerminal extends Item {
    public GarrisonTerminal() { super(new Properties().stacksTo(1)); }

    public static ItemStack equipped(Player player) {
        return ModList.get().isLoaded("curios") ? CuriosIntegration.equippedTerminal(player) : ItemStack.EMPTY;
    }

    public static ItemStack preferred(Player player) {
        var equipped = equipped(player);
        if (!equipped.isEmpty()) return equipped;
        for (var stack : player.getInventory().items) {
            if (stack.is(GarrisonContent.TERMINAL.get())) return stack;
        }
        var offhand = player.getOffhandItem();
        return offhand.is(GarrisonContent.TERMINAL.get()) ? offhand : ItemStack.EMPTY;
    }

    static void missing(Player player) {
        player.displayClientMessage(Component.translatable("message.pinkkicore.terminal_missing"), true);
    }

    public static void openPreferred(ServerPlayer player) {
        if (player.containerMenu == player.inventoryMenu && player.isAlive()) {
            open(player, preferred(player));
        }
    }

    private static void open(ServerPlayer player, ItemStack terminal) {
        if (terminal.isEmpty()) {
            missing(player);
            return;
        }
        player.openMenu(new SimpleMenuProvider((id, inventory, user) -> new TerminalMenu(id, terminal),
            terminal.getHoverName()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var terminal = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) open(serverPlayer, terminal);
        return InteractionResultHolder.sidedSuccess(terminal, level.isClientSide);
    }
}
