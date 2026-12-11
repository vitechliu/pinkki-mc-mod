package io.github.vitech.pinkkicore.forge.garrison;

import java.util.Locale;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public enum Covenant {
    PRECISION, SWIFTNESS, ARCANE, DEXTERITY, FORESIGHT, MIRACLE, FORTITUDE, CONVERGENCE;

    public static final int LIMIT = 999;
    private static final String TAG = "PinkkiCovenants";
    public final String id = name().toLowerCase(Locale.ROOT);

    public int layers(ItemStack terminal) {
        var data = terminal.getTagElement(TAG);
        return data == null ? 0 : Mth.clamp(data.getInt(id), 0, LIMIT);
    }

    public void deposit(ItemStack terminal, int amount) {
        int total = layers(terminal) + Math.min(LIMIT, amount);
        terminal.getOrCreateTagElement(TAG).putInt(id, Math.min(LIMIT, total));
    }
}
