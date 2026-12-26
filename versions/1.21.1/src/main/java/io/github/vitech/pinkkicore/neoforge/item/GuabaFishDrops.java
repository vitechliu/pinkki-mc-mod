package io.github.vitech.pinkkicore.neoforge.item;

import io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import java.util.function.Supplier;

public record GuabaFishDrops(Supplier<Item> item, int percent) {
    public static final List<GuabaFishDrops> POOL = List.of(
        new GuabaFishDrops(ModItems.GUABA, 50),
        new GuabaFishDrops(ModItems.THUNDER_GUABA, 20),
        new GuabaFishDrops(PinkOreContent.INGOT, 10),
        new GuabaFishDrops(ModItems.NIUMO, 5),
        new GuabaFishDrops(ModItems.ZA_FISH, 5),
        new GuabaFishDrops(ModItems.CLOUD_DREAM, 5),
        new GuabaFishDrops(ModItems.NETHER_DREAM, 5)
    );

    public static ItemStack roll(RandomSource random) {
        int ticket = random.nextInt(100);
        for (var drop : POOL) {
            if (ticket < drop.percent) return new ItemStack(drop.item.get());
            ticket -= drop.percent;
        }
        throw new IllegalStateException("Guaba fish drop percentages must total 100");
    }
}
