package io.github.vitech.pinkkicore.forge.niumo;

import net.minecraft.core.Holder;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** In vanilla 1.20.1 #bypasses_shield includes the entire #bypasses_armor tag. */
public final class SlashDamage extends DamageSource {
    public SlashDamage(Holder<DamageType> type, Player owner, Vec3 origin) {
        super(type, owner, owner, origin);
    }

    @Override public boolean is(TagKey<DamageType> tag) {
        return !tag.equals(DamageTypeTags.BYPASSES_SHIELD) && super.is(tag);
    }
}
