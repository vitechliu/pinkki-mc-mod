package io.github.vitech.pinkkicore.forge.garrison;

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
            if (covenant.layers(terminal) >= covenant.limit) return InteractionResultHolder.fail(held);
            int investor = Covenant.INVESTOR.layers(terminal);
            boolean doubled = investor >= 100 && GarrisonTerminal.equipped(player) == terminal
                && player.getRandom().nextInt(1000) < investor;
            held.shrink(covenant.deposit(terminal, held.getCount(), doubled));
            player.getInventory().setChanged();
            return InteractionResultHolder.consume(held);
        }
        return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
    }
}
