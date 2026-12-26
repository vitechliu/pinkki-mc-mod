package io.github.vitech.pinkkicore.neoforge.compressor;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CompressorMenu extends AbstractContainerMenu {
    private final CompressorEntity machine;
    private final ContainerLevelAccess access;
    private final DataSlot amount = DataSlot.standalone();
    private final DataSlot materialId = DataSlot.standalone();

    public CompressorMenu(int id, Inventory player, FriendlyByteBuf buf) {
        this(id, player, buf.readBlockPos(), null);
    }
    CompressorMenu(int id, Inventory player, CompressorEntity machine) {
        this(id, player, machine.getBlockPos(), machine);
    }
    private CompressorMenu(int id, Inventory player, BlockPos pos, CompressorEntity machine) {
        super(CompressorContent.MENU.get(), id);
        this.machine = machine;
        access = ContainerLevelAccess.create(player.player.level(), pos);
        SimpleContainer inventory = machine == null ? new SimpleContainer(2) : machine.inventory;
        addSlot(new Slot(inventory, 0, 17, 35) {
            @Override public boolean mayPlace(ItemStack stack) {
                if (machine != null) return inventory.canPlaceItem(0, stack);
                return count() < CompressionRecipe.BATCH_SIZE && (material().isEmpty() || material().is(stack.getItem()))
                    && player.player.level().getRecipeManager().getRecipeFor(CompressorContent.RECIPE.get(),
                        new io.github.vitech.pinkkicore.neoforge.workbench.MachineInput(stack), player.player.level()).isPresent();
            }
        });
        addSlot(new Slot(inventory, 1, 143, 35) {
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        for (int row = 0; row < 3; row++) for (int col = 0; col < 9; col++)
            addSlot(new Slot(player, 9 + row*9 + col, 8 + col*18, 95 + row*18));
        for (int col = 0; col < 9; col++) addSlot(new Slot(player, col, 8 + col*18, 153));
        addDataSlot(amount);
        addDataSlot(materialId);
    }

    @Override public void broadcastChanges() {
        if (machine != null) {
            amount.set(machine.count());
            materialId.set(Item.getId(machine.material().getItem()));
        }
        super.broadcastChanges();
    }
    public int count() { return machine == null ? amount.get() : machine.count(); }
    public ItemStack material() {
        return machine == null ? new ItemStack(Item.byId(materialId.get() & 0xffff)) : machine.material();
    }
    @Override public boolean stillValid(Player player) {
        return stillValid(access, player, CompressorContent.BLOCK.get())
            && (machine == null || !machine.isRemoved() && player.level().getBlockEntity(machine.getBlockPos()) == machine);
    }
    @Override public boolean clickMenuButton(Player player, int button) {
        if (button != 0 || machine == null || !stillValid(player) || player.isSpectator()) return false;
        machine.refund(player);
        return true;
    }
    @Override public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) return ItemStack.EMPTY;
        Slot slot = slots.get(index);
        ItemStack stack = slot.getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack before = stack.copy();
        if (index < 2) {
            if (!moveItemStackTo(stack, 2, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!slots.get(0).mayPlace(stack) || !moveItemStackTo(stack, 0, 1, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY); else slot.setChanged();
        slot.onTake(player, stack);
        return before;
    }
}
