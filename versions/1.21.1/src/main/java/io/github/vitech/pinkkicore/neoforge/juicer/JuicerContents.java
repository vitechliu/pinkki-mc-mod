package io.github.vitech.pinkkicore.neoforge.juicer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class JuicerContents extends BlockEntity {
    public static final int PROCESS_TICKS = 60;
    private int stock;
    private int elapsed;

    public JuicerContents(BlockPos pos, BlockState state) { super(InkJuicer.CONTENTS.get(), pos, state); }

    int stock() { return stock; }

    boolean insertOne() {
        if (stock >= 64) return false;
        stock++;
        setChanged();
        return true;
    }

    static void tick(Level level, BlockPos pos, BlockState state, JuicerContents machine) {
        if (machine.stock == 0 || !(level instanceof ServerLevel server)) return;
        machine.setChanged();
        if (++machine.elapsed < PROCESS_TICKS) return;
        Direction face = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        double x = pos.getX() + 0.5 + face.getStepX() * 0.68;
        double y = pos.getY() + 0.42;
        double z = pos.getZ() + 0.5 + face.getStepZ() * 0.68;
        ItemEntity ink = new ItemEntity(level, x, y, z, new ItemStack(Items.INK_SAC));
        ink.setDeltaMovement(face.getStepX() * 0.16, 0.055, face.getStepZ() * 0.16);
        ink.setDefaultPickUpDelay();
        machine.elapsed = 0;
        if (server.addFreshEntity(ink)) {
            machine.stock--;
            server.sendParticles(ParticleTypes.SQUID_INK, x, y, z, 4, 0.06, 0.04, 0.06, 0.012);
            server.playSound(null, pos, SoundEvents.SQUID_SQUIRT, SoundSource.BLOCKS, 0.24F, 1.15F);
        }
    }

    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Guaba", stock);
        tag.putInt("Elapsed", elapsed);
    }

    @Override public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        stock = Mth.clamp(tag.getInt("Guaba"), 0, 64);
        elapsed = stock == 0 ? 0 : Mth.clamp(tag.getInt("Elapsed"), 0, PROCESS_TICKS - 1);
    }
}
