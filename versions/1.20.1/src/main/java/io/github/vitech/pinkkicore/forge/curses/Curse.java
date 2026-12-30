package io.github.vitech.pinkkicore.forge.curses;

import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Stable bit assignments are part of player saves and the statue protocol. */
public enum Curse {
    MALICE(1, "malice", () -> Items.EMERALD_BLOCK),
    TERROR(2, "terror", () -> Items.SCULK),
    ANGER(4, "anger", () -> Items.MAGMA_BLOCK),
    HATRED(8, "hatred", () -> Items.PUMPKIN),
    DESPAIR(16, "despair", PinkOreContent.INGOT);

    public static final int COST = 5;
    public static final int ALL = 31;
    final int bit;
    private final String key;
    private final Supplier<Item> material;

    Curse(int bit, String key, Supplier<Item> material) {
        this.bit = bit;
        this.key = "curse.pinkkicore." + key;
        this.material = material;
    }

    public Item material() { return material.get(); }
    public Component title() { return Component.translatable(key); }
    public Component penalty() { return Component.translatable(key + ".penalty"); }
    public Component reward() { return Component.translatable(key + ".reward"); }
    public boolean lifted(int flags) { return (flags & bit) != 0; }
}
