package io.github.vitech.pinkkicore.neoforge.garrison;

import java.util.Locale;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public enum Covenant {
    PRECISION, SWIFTNESS, ARCANE, DEXTERITY, FORESIGHT, MIRACLE, FORTITUDE, CONVERGENCE;

    public static final int LIMIT = 999;
    private static final String TAG = "PinkkiCovenants";
    public final String id = name().toLowerCase(Locale.ROOT);

    public int layers(ItemStack terminal) {
        var data = terminal.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getCompound(TAG);
        return data == null ? 0 : Mth.clamp(data.getInt(id), 0, LIMIT);
    }

    public void deposit(ItemStack terminal, int amount) {
        int total = layers(terminal) + Math.min(LIMIT, amount);
        net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA, terminal, root -> {
            var data = root.getCompound(TAG);
            data.putInt(id, Math.min(LIMIT, total));
            root.put(TAG, data);
        });
    }
}
