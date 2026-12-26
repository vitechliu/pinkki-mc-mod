package io.github.vitech.pinkkicore.neoforge.item;

import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public final class GuabaSourceItem extends Item {
    public GuabaSourceItem() { super(new Properties()); }

    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel();
        var floor = context.getClickedPos();
        var player = context.getPlayer();
        if (player == null || context.getClickedFace() != Direction.UP
                || !level.getBlockState(floor).isFaceSturdy(level, floor, Direction.UP)) return InteractionResult.PASS;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        var pos = floor.above();
        if (!server.mayInteract(player, floor) || !player.mayUseItemAt(pos, Direction.UP, context.getItemInHand())) return InteractionResult.FAIL;
        var rat = ModEntities.LITTLE_WHITE_RAT.get().create(server);
        if (rat == null) return InteractionResult.FAIL;
        rat.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0);
        var box = rat.getBoundingBox();
        if (box.maxY > level.getMaxBuildHeight() || !level.getWorldBorder().isWithinBounds(box)
                || !level.noCollision(rat, box) || !level.getEntitiesOfClass(LivingEntity.class, box).isEmpty()
                || !server.addFreshEntity(rat)) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
}
