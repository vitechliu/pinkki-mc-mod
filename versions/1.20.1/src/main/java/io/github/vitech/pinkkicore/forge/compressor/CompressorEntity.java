package io.github.vitech.pinkkicore.forge.compressor;

import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public final class CompressorEntity extends BlockEntity implements MenuProvider {
    static final int INPUT = 0, OUTPUT = 1;
    private static final int[] INPUT_SLOTS = {INPUT}, OUTPUT_SLOTS = {OUTPUT}, NO_SLOTS = {};
    private ItemStack material = ItemStack.EMPTY;
    private int count;
    final MachineInventory inventory = new MachineInventory();
    private final SimpleContainer sample = new SimpleContainer(1);
    private final RecipeManager.CachedCheck<SimpleContainer, CompressionRecipe> recipes =
        RecipeManager.createCheck(CompressorContent.RECIPE.get());
    private LazyOptional<IItemHandler> inlet = port(Direction.UP);
    private LazyOptional<IItemHandler> outlet = port(Direction.DOWN);

    public CompressorEntity(BlockPos pos, BlockState state) {
        super(CompressorContent.ENTITY.get(), pos, state);
        inventory.addListener(changed -> setChanged());
    }

    private CompressionRecipe recipeFor(ItemStack stack) {
        if (level == null || stack.isEmpty()) return null;
        sample.setItem(0, stack.copyWithCount(1));
        return recipes.getRecipeFor(sample, level).orElse(null);
    }

    final class MachineInventory extends SimpleContainer implements WorldlyContainer {
        MachineInventory() { super(2); }

        @Override public boolean canPlaceItem(int slot, ItemStack stack) {
            return slot == INPUT && count < CompressionRecipe.BATCH_SIZE
                && (material.isEmpty() || ItemStack.isSameItemSameTags(material, stack)) && recipeFor(stack) != null;
        }
        @Override public int[] getSlotsForFace(Direction face) {
            return face == Direction.UP ? INPUT_SLOTS : face == Direction.DOWN ? OUTPUT_SLOTS : NO_SLOTS;
        }
        @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction face) {
            return face == Direction.UP && canPlaceItem(slot, stack);
        }
        @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
            return face == Direction.DOWN && slot == OUTPUT;
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CompressorEntity machine) {
        machine.process();
    }

    private void process() {
        ItemStack input = inventory.getItem(INPUT);
        if (input.isEmpty() && count < CompressionRecipe.BATCH_SIZE) return;
        CompressionRecipe recipe = recipeFor(material.isEmpty() ? input : material);
        if (recipe == null) return;
        if (!input.isEmpty() && count < recipe.inputCount()
                && (material.isEmpty() || ItemStack.isSameItemSameTags(material, input))) {
            int consumed = Math.min(input.getCount(), recipe.inputCount() - count);
            material = input.copyWithCount(1);
            count += consumed;
            inventory.removeItem(INPUT, consumed);
            setChanged();
        }
        if (count != recipe.inputCount()) return;
        ItemStack output = inventory.getItem(OUTPUT);
        ItemStack result = recipe.getResultItem(level.registryAccess());
        if (!output.isEmpty() && (!ItemStack.isSameItemSameTags(output, result)
                || output.getCount() + result.getCount() > output.getMaxStackSize())) return;
        count = 0;
        material = ItemStack.EMPTY;
        inventory.setItem(OUTPUT, result.copyWithCount(output.getCount() + result.getCount()));
    }

    int count() { return count; }
    ItemStack material() { return material; }

    private void returnInput(Consumer<ItemStack> receive) {
        int remaining = count;
        ItemStack sample = material;
        count = 0;
        material = ItemStack.EMPTY;
        ItemStack queued = inventory.removeItemNoUpdate(INPUT);
        setChanged();
        if (!queued.isEmpty()) receive.accept(queued);
        while (remaining > 0) {
            int size = Math.min(remaining, sample.getMaxStackSize());
            receive.accept(sample.copyWithCount(size));
            remaining -= size;
        }
    }

    void refund(Player player) {
        returnInput(stack -> {
            player.getInventory().add(stack);
            if (!stack.isEmpty()) player.drop(stack, false);
        });
    }

    void dropContents() {
        Consumer<ItemStack> drop = stack -> Containers.dropItemStack(level,
            worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
        returnInput(drop);
        drop.accept(inventory.removeItemNoUpdate(OUTPUT));
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        return new CompressorMenu(id, playerInventory, this);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Input", inventory.getItem(INPUT).save(new CompoundTag()));
        tag.put("Output", inventory.getItem(OUTPUT).save(new CompoundTag()));
        tag.put("Material", material.save(new CompoundTag()));
        tag.putInt("Count", count);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        inventory.setItem(INPUT, ItemStack.of(tag.getCompound("Input")));
        inventory.setItem(OUTPUT, ItemStack.of(tag.getCompound("Output")));
        material = ItemStack.of(tag.getCompound("Material"));
        count = material.isEmpty() ? 0 : Math.max(0, Math.min(CompressionRecipe.BATCH_SIZE, tag.getInt("Count")));
        if (count == 0) material = ItemStack.EMPTY;
    }

    private LazyOptional<IItemHandler> port(Direction side) {
        return LazyOptional.of(() -> new SidedInvWrapper(inventory, side));
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side) {
        if (!isRemoved() && cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side == Direction.UP) return inlet.cast();
            if (side == Direction.DOWN) return outlet.cast();
        }
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() {
        super.invalidateCaps();
        inlet.invalidate();
        outlet.invalidate();
    }
    @Override public void reviveCaps() {
        super.reviveCaps();
        inlet = port(Direction.UP);
        outlet = port(Direction.DOWN);
    }
}
