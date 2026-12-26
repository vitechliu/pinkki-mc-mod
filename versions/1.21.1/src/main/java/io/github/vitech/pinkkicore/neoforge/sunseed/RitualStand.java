package io.github.vitech.pinkkicore.neoforge.sunseed;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.SimpleContainer;
import io.github.vitech.pinkkicore.neoforge.workbench.MachineInput;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public final class RitualStand extends BlockEntity {
    // Clockwise from north. The recipe and JEI use the same slot order.
    public static final int[][] RING = {{0,-2},{1,-1},{2,0},{1,1},{0,2},{-1,1},{-2,0},{-1,-1}};
    private static final int DURATION = 60;
    private static final DustParticleOptions GREEN = dust(0x83dc66);
    private static final DustParticleOptions PINK = dust(0xf29bc6);
    private static final DustParticleOptions VIOLET = dust(0xc291fb);
    private static final DustParticleOptions GOLD = dust(0xf8d568);
    private ItemStack displayed = ItemStack.EMPTY;
    private ItemStack pending = ItemStack.EMPTY;
    private BlockPos owner;
    private int elapsed;

    public RitualStand(BlockPos pos, BlockState state) { super(Sunseed.STAND.get(), pos, state); }
    public ItemStack displayed() { return displayed; }
    private static DustParticleOptions dust(int color) {
        return new DustParticleOptions(new Vector3f((color >> 16) / 255f, ((color >> 8) & 255) / 255f, (color & 255) / 255f), 1);
    }
    private void changed() {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    private boolean locked(ServerLevel world) {
        if (owner == null) return false;
        if (!world.hasChunkAt(owner)) return true;
        if (world.getBlockEntity(owner) instanceof RitualStand shrine && !shrine.pending.isEmpty()) return true;
        owner = null;
        setChanged();
        return false;
    }
    void use(ServerLevel world, Player player, boolean shrine) {
        if (locked(world) || !pending.isEmpty()) return;
        if (!displayed.isEmpty()) {
            player.getInventory().add(displayed);
            changed();
        } else if (shrine) {
            start(world);
        } else if (!player.getMainHandItem().isEmpty()) {
            displayed = player.getMainHandItem().split(1);
            changed();
        }
    }
    private RitualStand post(ServerLevel world, int i) {
        var p = worldPosition.offset(RING[i][0], 0, RING[i][1]);
        return world.hasChunkAt(p) && world.getBlockEntity(p) instanceof RitualStand stand
            && stand.getBlockState().is(Sunseed.POST.get()) ? stand : null;
    }
    private void start(ServerLevel world) {
        var inputs = new MachineInput(new ItemStack[8]);
        for (int i = 0; i < 8; i++) {
            RitualStand post = post(world, i);
            if (post == null || post.locked(world) || post.displayed.isEmpty()) return;
            inputs.stacks()[i] = post.displayed.copy();
        }
        world.getRecipeManager().getRecipeFor(Sunseed.RITUAL.get(), inputs, world).ifPresent(recipe -> {
            pending = recipe.value().assemble(inputs, world.registryAccess());
            elapsed = 0;
            for (int i = 0; i < 8; i++) {
                RitualStand post = post(world, i);
                post.owner = worldPosition;
                post.setChanged();
            }
            changed();
            sound(world, SoundEvents.WOOD_PLACE, 0.65f);
        });
    }
    void advance(ServerLevel world) {
        if (pending.isEmpty()) return;
        // A ring crossing a chunk boundary resumes when all its posts are loaded.
        for (int[] offset : RING) if (!world.hasChunkAt(worldPosition.offset(offset[0], 0, offset[1]))) return;
        for (int i = 0; i < 8; i++) {
            RitualStand post = post(world, i);
            if (post == null || !worldPosition.equals(post.owner) || post.displayed.isEmpty()) {
                release(world, false);
                return;
            }
        }
        elapsed++;
        particles(world);
        if (elapsed == 26 || elapsed == 43) sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, elapsed == 26 ? 0.8f : 1.2f);
        if (elapsed >= DURATION) {
            displayed = pending;
            release(world, true);
            sound(world, SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6f);
        } else setChanged();
    }
    private void particles(ServerLevel world) {
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY(), z = worldPosition.getZ() + 0.5;
        if (elapsed <= 20) {
            int[] offset = RING[Math.min(7, (elapsed - 1) * 8 / 20)];
            world.sendParticles(GREEN, x + offset[0], y + 0.35, z + offset[1], 4, 0.17, 0.25, 0.17, 0);
        } else if (elapsed <= 50) {
            world.sendParticles(VIOLET, x, y + 0.85, z, 1 + (elapsed-20)/8, 0.21, 0.22, 0.21, 0);
            double t = (elapsed - 20) / 30.0, curve = Math.sin(Math.PI * t) * 0.18;
            for (int i = 0; i < 8; i++) {
                int[] offset = RING[i];
                world.sendParticles(i % 2 == 0 ? GREEN : PINK, x + offset[0]*(1-t) - offset[1]*curve,
                    y + 0.15 + t, z + offset[1]*(1-t) + offset[0]*curve, 2, 0.035, 0.035, 0.035, 0);
            }
        } else {
            for (int i = 0; i < 12; i++) {
                double angle = i * Math.PI / 6 + elapsed * 0.2;
                world.sendParticles(i % 2 == 0 ? GREEN : GOLD, x + Math.cos(angle)*0.42,
                    y + 1.1 + (elapsed-50)*0.025, z + Math.sin(angle)*0.42, 1, 0, 0, 0, 0);
            }
        }
    }
    private void sound(ServerLevel world, SoundEvent sound, float pitch) {
        world.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.9f, pitch);
    }
    private void release(ServerLevel world, boolean consume) {
        for (int i = 0; i < 8; i++) {
            RitualStand post = post(world, i);
            if (post != null && worldPosition.equals(post.owner)) {
                post.owner = null;
                if (consume) post.displayed = ItemStack.EMPTY;
                post.changed();
            }
        }
        pending = ItemStack.EMPTY;
        elapsed = 0;
        changed();
    }
    void removed(ServerLevel world) {
        if (!pending.isEmpty()) release(world, false);
        if (owner != null && world.hasChunkAt(owner) && world.getBlockEntity(owner) instanceof RitualStand shrine) shrine.release(world, false);
        if (!displayed.isEmpty()) Block.popResource(world, worldPosition, displayed);
    }
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Display", displayed.saveOptional(registries));
        tag.put("Pending", pending.saveOptional(registries));
        tag.putInt("Elapsed", elapsed);
        if (owner != null) tag.putLong("Owner", owner.asLong());
    }
    @Override public void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        displayed = ItemStack.parseOptional(registries, tag.getCompound("Display"));
        pending = ItemStack.parseOptional(registries, tag.getCompound("Pending"));
        elapsed = tag.getInt("Elapsed");
        owner = tag.contains("Owner") ? BlockPos.of(tag.getLong("Owner")) : null;
    }
    @Override public CompoundTag getUpdateTag(net.minecraft.core.HolderLookup.Provider registries) { return saveWithoutMetadata(registries); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
