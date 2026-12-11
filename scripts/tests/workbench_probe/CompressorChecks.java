package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.compressor.*;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.items.IItemHandler;

final class CompressorChecks {
    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("compressor: " + label);
    }

    private static void feed(CompressorEntity machine, IItemHandler top, Item item, int amount) {
        while (amount > 0) {
            int count = Math.min(64, amount);
            check(top.insertItem(0, new ItemStack(item, count), false).isEmpty(), "top accepts " + count);
            tick(machine);
            amount -= count;
        }
    }

    private static void tick(CompressorEntity machine) {
        CompressorEntity.serverTick(machine.getLevel(), machine.getBlockPos(), machine.getBlockState(), machine);
    }

    static void run(ServerLevel level, FakePlayer player) {
        BlockPos pos = new BlockPos(14, 100, 14);
        player.setPos(14, 100, 15);
        player.getInventory().clearContent();
        var grid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        Item guaba = ModItems.GUABA.get(), ingot = PinkOreContent.INGOT.get();
        for (int i = 0; i < 9; i++) grid.setItem(i, new ItemStack(i == 4 ? guaba : i % 2 == 0 ? Items.OBSIDIAN : Items.REDSTONE));
        var crafting = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow();
        check(crafting.assemble(grid, level.registryAccess()).is(CompressorContent.ITEM.get()), "exact crafting grid");
        grid.setItem(0, new ItemStack(Items.COBBLESTONE));
        check(!crafting.matches(grid, level), "wrong corner");

        level.setBlockAndUpdate(pos, CompressorContent.BLOCK.get().defaultBlockState());
        var machine = (CompressorEntity) level.getBlockEntity(pos);
        var menu = (CompressorMenu) machine.createMenu(8, player.getInventory(), player);
        var top = machine.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElseThrow(AssertionError::new);
        var bottom = machine.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).orElseThrow(AssertionError::new);
        check(!machine.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.NORTH).isPresent(), "closed side");
        check(!top.insertItem(0, new ItemStack(Items.DIRT), true).isEmpty(), "unsupported ingredient");
        feed(machine, top, guaba, 960);
        check(menu.count() == 960 && bottom.getStackInSlot(0).isEmpty(), "partial stacks");
        check(!top.insertItem(0, new ItemStack(ingot), false).isEmpty(), "mixed material");
        player.getInventory().setItem(9, new ItemStack(guaba, 64));
        check(!menu.quickMoveStack(player, 2).isEmpty(), "shift-click feed");
        tick(machine);
        check(menu.count() == 0 && menu.getSlot(0).getItem().getCount() == 24, "exact threshold");
        tick(machine);
        check(menu.count() == 24 && menu.getSlot(1).getItem().is(ModItems.GUABA_SOUL.get()), "soul and remainder");
        check(menu.clickMenuButton(player, 0) && player.getInventory().countItem(guaba) == 24, "refund");
        feed(machine, top, ingot, 999);
        check(menu.count() == 999 && !bottom.insertItem(0, new ItemStack(guaba), false).isEmpty(), "bottom output only");
        feed(machine, top, ingot, 1);
        tick(machine);
        check(menu.count() == 1000 && bottom.getStackInSlot(0).getCount() == 1, "incompatible output waits");

        var tag = machine.saveWithFullMetadata();
        level.removeBlockEntity(pos);
        machine = new CompressorEntity(pos, CompressorContent.BLOCK.get().defaultBlockState());
        machine.load(tag);
        level.setBlockEntity(machine);
        check(!menu.stillValid(player), "old menu invalid");
        menu = (CompressorMenu) machine.createMenu(9, player.getInventory(), player);
        top = machine.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElseThrow(AssertionError::new);
        bottom = machine.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).orElseThrow(AssertionError::new);
        check(menu.count() == 1000 && menu.material().is(ingot), "batch survives reload");
        check(bottom.extractItem(0, 64, false).is(ModItems.GUABA_SOUL.get()), "extract first product");
        tick(machine);
        tick(machine);
        check(menu.count() == 0 && bottom.getStackInSlot(0).is(ModItems.PINK_SINGULARITY.get())
            && bottom.getStackInSlot(0).getCount() == 1, "single pink singularity after unblock");
        menu.getSlot(1).set(new ItemStack(ModItems.PINK_SINGULARITY.get(), 64));
        feed(machine, top, ingot, 1000);
        check(menu.count() == 1000 && bottom.getStackInSlot(0).getCount() == 64, "full output waits");
        bottom.extractItem(0, 1, false);
        tick(machine);
        check(menu.count() == 0 && bottom.getStackInSlot(0).getCount() == 64, "refill exactly once");
        bottom.extractItem(0, 64, false);
        var zoneIngot = io.github.vitech.pinkkicore.forge.zone.Zone.INGOT.get();
        feed(machine, top, zoneIngot, 999);
        check(menu.count() == 999 && bottom.getStackInSlot(0).isEmpty(), "incomplete Zone Soul");
        feed(machine, top, zoneIngot, 1);
        var soul = bottom.extractItem(0, 64, false);
        check(soul.is(io.github.vitech.pinkkicore.forge.zone.Zone.SOUL.get()) && soul.getCount() == 1, "1000 Zone Ingots yield one Zone Soul");
        feed(machine, top, guaba, 127);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        int dropped = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1)).stream()
            .map(ItemEntity::getItem).filter(s -> s.is(guaba)).mapToInt(ItemStack::getCount).sum();
        check(dropped == 127, "break returns accumulated input exactly once");
        System.out.println("WORKBENCH compressor crafting, automation, two batches, refund, reload, blocked output and break PASS");
    }
}
