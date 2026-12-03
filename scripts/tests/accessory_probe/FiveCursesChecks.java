package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.item.ModItems;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import static pinkkicore.test.AccessoryProbe.check;
import static pinkkicore.test.AccessoryProbe.player;

final class FiveCursesChecks {
    private static final String RITUAL = "呜呜呜";

    static void run(ServerLevel level) {
        var player = player(level);
        login(player);
        var slots = slots(player);
        check(slots.getSlots() == 4 && isRing(slots, 0), "fresh player first slot");
        var other = player(level);
        login(other);
        for (var mode : new GameType[]{GameType.SURVIVAL, GameType.CREATIVE}) {
            player.setGameMode(mode);
            check(player.isCreative() == (mode == GameType.CREATIVE), "test gamemode");
            var menuSlot = new net.minecraftforge.items.SlotItemHandler(slots, 0, 0, 0);
            check(!menuSlot.mayPickup(player), "menu pickup allowed in " + mode);
            check(slots.extractItem(0, 1, true).isEmpty() && slots.extractItem(0, 1, false).isEmpty(),
                "ring removable in " + mode);
            check(!slots.insertItem(0, new ItemStack(ModItems.FAVORITE_PERSON.get()), false).isEmpty()
                && isRing(slots, 0), "occupied ring replaced");
        }
        player.setGameMode(GameType.SURVIVAL);
        var drops = new ArrayList<ItemEntity>();
        MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(player, player.damageSources().generic(), drops, 0, false));
        check(isRing(slots, 0) && drops.stream().noneMatch(d -> d.getItem().is(ModItems.RING_OF_FIVE_CURSES.get())),
            "ring dropped on death");
        var respawned = respawn(player);
        check(isRing(slots(respawned), 0), "Curios death clone lost equipped ring");
        chat(respawned, RITUAL + "！");
        chat(respawned, "我说" + RITUAL);
        level.getServer().getCommands().performPrefixedCommand(respawned.createCommandSourceStack().withPermission(4), "say " + RITUAL);
        check(isRing(slots(respawned), 0), "command or partial match removed ring");
        check(!AdvancementChecks.done(respawned, "special/ring_destroyed"), "ritual awarded before destruction");
        chat(respawned, RITUAL);
        check(AdvancementChecks.done(respawned, "special/ring_destroyed")
            && !AdvancementChecks.done(other, "special/ring_destroyed"), "ritual award not isolated");
        check(slots(respawned).getStackInSlot(0).isEmpty() && isRing(slots(other), 0), "chat did not isolate sender");

        var afterDeath = respawn(respawned);
        var loaded = player(level);
        loaded.load(afterDeath.saveWithoutId(new CompoundTag()));
        login(loaded);
        retry(loaded);
        check(slots(loaded).getStackInSlot(0).isEmpty(), "ring reissued after ritual, death and relog");
        loaded.getInventory().setItem(0, new ItemStack(ModItems.RING_OF_FIVE_CURSES.get()));
        chat(loaded, RITUAL);
        check(loaded.getInventory().getItem(0).is(ModItems.RING_OF_FIVE_CURSES.get()), "ritual destroyed carried ring");

        var existing = player(level);
        var existingSlots = slots(existing);
        existingSlots.setStackInSlot(3, new ItemStack(ModItems.RING_OF_FIVE_CURSES.get()));
        login(existing);
        check(existingSlots.getStackInSlot(0).isEmpty() && isRing(existingSlots, 3), "duplicate existing ring");
        existingSlots.setStackInSlot(3, ItemStack.EMPTY);
        login(existing);
        check(existingSlots.getStackInSlot(0).isEmpty(), "pre-equipped ring was not recorded");

        var full = player(level);
        var fullSlots = slots(full);
        var accessory = new ItemStack(ModItems.FAVORITE_PERSON.get());
        accessory.setHoverName(Component.literal("纪念粉饰"));
        for (int i = 0; i < fullSlots.getSlots(); i++) fullSlots.setStackInSlot(i, accessory.copy());
        fullSlots.getStackInSlot(0).enchant(Enchantments.BINDING_CURSE, 1);
        for (int i = 0; i < full.getInventory().items.size(); i++)
            full.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
        login(full);
        for (int i = 0; i < fullSlots.getSlots(); i++)
            check(fullSlots.getStackInSlot(i).is(accessory.getItem()), "full inventory lost an accessory");
        full.getInventory().setItem(20, ItemStack.EMPTY);
        retry(full);
        check(isRing(fullSlots, 1) && fullSlots.getStackInSlot(0).isEnchanted(), "first removable slot");
        check(ItemStack.matches(full.getInventory().getItem(20), accessory), "displaced item lost its NBT");
        check(fullSlots.getStackInSlot(2).is(accessory.getItem()) && fullSlots.getStackInSlot(3).is(accessory.getItem()),
            "unrelated accessories changed");
        System.out.println("ACCESSORY five curses: grant, blocked slots, full backpack retry, binding, death, relog and public chat PASS");
    }

    private static ServerPlayer respawn(ServerPlayer old) {
        var replacement = player(old.serverLevel());
        replacement.restoreFrom(old, false);
        return replacement;
    }

    private static void chat(ServerPlayer player, String raw) {
        var message = ForgeHooks.getServerChatSubmittedDecorator().decorate(player, Component.literal(raw)).join();
        check(message != null && raw.equals(message.getString()), "chat suppressed or rewritten");
        var drained = new CompletableFuture<Void>();
        player.server.tell(new TickTask(player.server.getTickCount(), () -> drained.complete(null)));
        player.server.managedBlock(drained::isDone);
    }

    private static void login(ServerPlayer player) {
        MinecraftForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
    }

    private static void retry(ServerPlayer player) {
        player.tickCount = 20;
        MinecraftForge.EVENT_BUS.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
    }

    private static IDynamicStackHandler slots(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("pinkki").orElseThrow().getStacks();
    }

    private static boolean isRing(IDynamicStackHandler slots, int index) {
        return slots.getStackInSlot(index).is(ModItems.RING_OF_FIVE_CURSES.get());
    }
}
