package io.github.vitech.pinkkicore.forge.parasol;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Per-player transient state. Input is predicted locally, cooldowns live in the player's saved data. */
public final class ParasolState {
    public interface Holder {
        ParasolState pinkkicore$parasol();
    }

    public static ParasolState of(Player player) { return ((Holder)player).pinkkicore$parasol(); }

    public boolean holdingJump;
    private boolean tickingEffects;
    private boolean pendingBuffs;

    public void beginEffects() { tickingEffects = true; }

    public void endEffects(ServerPlayer player) {
        tickingEffects = false;
        if (pendingBuffs) {
            pendingBuffs = false;
            if (player.isAlive()) Parasol.grantBuffs(player);
        }
    }

    void grant(ServerPlayer player) {
        // Poison and wither can hit inside LivingEntity.tickEffects' iterator.
        if (tickingEffects) pendingBuffs = true;
        else Parasol.grantBuffs(player);
    }
}
