package io.github.vitech.pinkkicore.neoforge.garrison;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CovenantItem extends Item {
    private final Covenant covenant;

    public CovenantItem(Covenant covenant) {
        super(new Properties());
        this.covenant = covenant;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var held = player.getItemInHand(hand);
        if (!level.isClientSide) {
            var terminal = GarrisonTerminal.preferred(player);
            if (terminal.isEmpty()) {
                GarrisonTerminal.missing(player);
                return InteractionResultHolder.fail(held);
            }
            covenant.deposit(terminal, held.getCount());
            held.shrink(held.getCount());
            player.getInventory().setChanged();
            return InteractionResultHolder.consume(ItemStack.EMPTY);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }
}
