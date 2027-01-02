package io.github.vitech.pinkkicore.forge.garrison;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public enum Covenant {
    PRECISION, ASSAULT, ARCANE, SWIFTNESS, DEXTERITY, FORTITUDE, SUPPORT, CONVERGENCE,
    DEFIANCE, DEFENSE(1, false), FORESIGHT(999, true), MIRACLE(999, true),
    INVESTOR(999, true), HARMONY(1, true), MASTERY(2, true);

    private static final String TAG = "PinkkiCovenants";
    private static final String ACTIVE = "Active";
    public final String id = name().toLowerCase(Locale.ROOT);
    public final int limit;
    public final boolean passive;

    Covenant() { this(999, false); }
    Covenant(int limit, boolean passive) {
        this.limit = limit;
        this.passive = passive;
    }

    public int layers(ItemStack terminal) {
        var data = terminal.getTagElement(TAG);
        return data == null ? 0 : Mth.clamp(data.getInt(id), 0, limit);
    }

    public static int capacity(ItemStack terminal) {
        return 3 + HARMONY.layers(terminal) + (FORESIGHT.layers(terminal) >= 150 ? 1 : 0);
    }

    // An empty selection is intentional. Only legacy stacks lack the Active compound.
    private static CompoundTag selection(ItemStack terminal) {
        var data = terminal.getOrCreateTagElement(TAG);
        if (data.contains(ACTIVE, CompoundTag.TAG_COMPOUND)) return data.getCompound(ACTIVE);
        var selected = new CompoundTag();
        Arrays.stream(values()).filter(c -> !c.passive && c.layers(terminal) > 0)
            .sorted(Comparator.comparingInt((Covenant c) -> c.layers(terminal)).reversed())
            .limit(capacity(terminal)).forEach(c -> selected.putBoolean(c.id, true));
        data.put(ACTIVE, selected);
        return selected;
    }

    public int activeLayers(ItemStack terminal) {
        int count = layers(terminal);
        return count == 0 || passive || selection(terminal).getBoolean(id) ? count : 0;
    }

    public static int used(ItemStack terminal) {
        int n = 0;
        for (var c : values()) if (!c.passive && c.activeLayers(terminal) > 0) n++;
        return n;
    }

    public boolean setActive(ItemStack terminal, boolean enabled) {
        if (passive || layers(terminal) == 0 || enabled == (activeLayers(terminal) > 0)) return false;
        if (enabled && used(terminal) >= capacity(terminal)) return false;
        if (enabled) selection(terminal).putBoolean(id, true);
        else selection(terminal).remove(id);
        return true;
    }

    public void deposit(ItemStack terminal, int amount) { deposit(terminal, amount, false); }

    public int deposit(ItemStack terminal, int amount, boolean doubled) {
        int before = layers(terminal);
        int rate = doubled ? 2 : 1;
        int consumed = Math.min(amount, (limit - before + rate - 1) / rate);
        if (consumed <= 0) return 0;
        // Freeze the legacy selection before changing ranks or unlocking another slot.
        var selected = selection(terminal);
        if (before == 0 && !passive && used(terminal) < capacity(terminal)) selected.putBoolean(id, true);
        terminal.getOrCreateTagElement(TAG).putInt(id, Math.min(limit, before + consumed * rate));
        return consumed;
    }

    public static double boost(int layers, int mastery) {
        return layers * (10 + mastery) / 10000.0;
    }

    public static int health(int layers) { return layers == 999 ? 20 : layers / 50; }
}
