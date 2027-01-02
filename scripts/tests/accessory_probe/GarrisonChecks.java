package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.garrison.*;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import java.util.ArrayList;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;
import static pinkkicore.test.AccessoryProbe.check;

final class GarrisonChecks {
    private static final UUID OWNER = UUID.fromString("63787cb4-beb6-4fe1-85b2-f310d845f537");

    static void run(ServerLevel level) {
        var player = AccessoryProbe.player(level, OWNER);
        var recipeGrid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
        recipeGrid.setItem(1, new ItemStack(Items.REDSTONE_TORCH));
        recipeGrid.setItem(4, ModItems.GUABA.get().getDefaultInstance());
        for (int i : new int[]{3, 5, 6, 7, 8}) recipeGrid.setItem(i, PinkOreContent.INGOT.get().getDefaultInstance());
        var main = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, recipeGrid, level)
            .orElseThrow().assemble(recipeGrid, level.registryAccess());
        check(main.is(GarrisonContent.TERMINAL.get()) && main.getMaxStackSize() == 1, "terminal recipe");
        use(player, Covenant.SWIFTNESS, 30);
        check(player.getMainHandItem().getCount() == 30, "no terminal must preserve stack");

        for (int count : new int[]{0, 1, 300, 999}) {
            var sample = main.copy();
            for (var covenant : Covenant.values()) covenant.deposit(sample, count);
            var menu = new TerminalMenu(0, sample);
            for (var covenant : Covenant.values()) check(menu.layers(covenant) == Math.min(count, covenant.limit), "display " + count + " " + covenant);
        }
        var old = main.copy();
        var tag = old.getOrCreateTagElement("PinkkiCovenants");
        for (var c : new Covenant[]{Covenant.SWIFTNESS, Covenant.ARCANE, Covenant.FORTITUDE, Covenant.PRECISION})
            tag.putInt(c.id, 200 + c.ordinal());
        tag.putInt(Covenant.PRECISION.id, 1);
        check(Covenant.used(old) == 3 && Covenant.PRECISION.activeLayers(old) == 0, "legacy top three");
        Covenant.HARMONY.deposit(old, 1);
        Covenant.FORESIGHT.deposit(old, 150);
        check(Covenant.capacity(old) == 5 && Covenant.used(old) == 3, "expansion leaves empty slots");
        Covenant.PRECISION.deposit(old, 900);
        check(Covenant.PRECISION.activeLayers(old) == 0, "no re-ranking");
        check(Covenant.MASTERY.deposit(old, 5, true) == 1 && Covenant.MASTERY.layers(old) == 2, "double mastery");
        check(Covenant.HARMONY.deposit(old, 5, true) == 0, "full special");
        check(Covenant.SUPPORT.deposit(old, 994, false) == 994 && Covenant.SUPPORT.deposit(old, 20, true) == 3
            && Covenant.SUPPORT.layers(old) == 999, "odd overflow");
        var spare = main.copy();
        player.getInventory().setItem(10, spare);
        player.setItemInHand(InteractionHand.OFF_HAND, main);
        for (var covenant : Covenant.values()) {
            use(player, covenant, 1);
            check(covenant.layers(spare) == 1 && covenant.layers(main) == 0, "inventory priority " + covenant);
        }
        GarrisonTerminal.openPreferred(player);
        check(player.containerMenu instanceof TerminalMenu view && view.layers(Covenant.ARCANE) == 1, "shortcut inventory target");
        var edit = (TerminalMenu)player.containerMenu;
        check(edit.used() == 3 && edit.capacity() == 4, "menu counts");
        check(edit.clickMenuButton(player, 2 * Covenant.SWIFTNESS.ordinal() + 1), "activate");
        check(!edit.clickMenuButton(player, 2 * Covenant.SUPPORT.ordinal() + 1), "full rejection");
        check(!edit.clickMenuButton(player, 2 * Covenant.HARMONY.ordinal()), "locked passive");
        check(edit.clickMenuButton(player, 2 * Covenant.ARCANE.ordinal()), "deactivate");
        check(!edit.clickMenuButton(player, -1) && !edit.clickMenuButton(player, 99), "bad buttons");
        player.closeContainer();
        check(!edit.clickMenuButton(player, 2 * Covenant.ARCANE.ordinal() + 1), "stale menu");
        player.gameMode.useItem(player, level, main, InteractionHand.OFF_HAND);
        check(player.containerMenu instanceof TerminalMenu menu && menu.layers(Covenant.ARCANE) == 0, "right click hand target");
        player.closeContainer();

        Covenant.SWIFTNESS.deposit(main, 980);
        if (ModList.get().isLoaded("curios")) Equipped.run(player, main, spare);
        else {
            player.getInventory().setItem(1, main);
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            use(player, Covenant.SWIFTNESS, 30);
            check(GarrisonTerminal.equipped(player).isEmpty(), "no Curios wearer");
            check(player.getAttributeValue(Attributes.MOVEMENT_SPEED) == player.getAttributeBaseValue(Attributes.MOVEMENT_SPEED), "inventory buff");
        }
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.CREATIVE);
        use(player, Covenant.SWIFTNESS, 3);
        check(player.getMainHandItem().getCount() == 3 && Covenant.SWIFTNESS.layers(main) == 999
            && Covenant.SWIFTNESS.layers(spare) == 1, "full terminal preserves items");
        level.getServer().getPlayerList().remove(player);
        System.out.println("ACCESSORY terminal: recipe, priorities, fifteen counters, menu, overflow and player save PASS");
    }

    static void restore(ServerLevel level) {
        var player = AccessoryProbe.player(level, OWNER);
        check(level.getServer().getPlayerList().load(player) != null, "player save missing");
        var main = GarrisonTerminal.preferred(player);
        var spare = player.getInventory().getItem(10);
        check(Covenant.SWIFTNESS.layers(main) == 999 && Covenant.SWIFTNESS.layers(spare) == 1, "cold restart counters");
        check(Covenant.ARCANE.activeLayers(spare) == 0 && Covenant.SWIFTNESS.activeLayers(spare) == 1, "saved selection");
        int expectedArcane = ModList.get().isLoaded("curios") ? 999 : 0;
        check(Covenant.ARCANE.layers(spare) == 1 && Covenant.ARCANE.layers(main) == expectedArcane,
            "per-terminal ownership: spare=" + Covenant.ARCANE.layers(spare) + ", main=" + Covenant.ARCANE.layers(main));
        check(GarrisonTerminal.equipped(player).isEmpty() != ModList.get().isLoaded("curios"), "saved equipped slot");
        System.out.println("ACCESSORY terminal: two distinct terminals survived server restart PASS");
    }

    private static void use(ServerPlayer player, Covenant covenant, int count) {
        var stack = new ItemStack(GarrisonContent.item(covenant), count);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItem(player, player.level(), stack, InteractionHand.MAIN_HAND);
    }

    private static void near(double actual, double expected, String label) {
        check(Math.abs(actual - expected) < 0.0001, label + ": " + actual + " != " + expected);
    }

    private static final class Equipped {
        static void swap(ServerPlayer player, ItemStack stack) {
            CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("pinkki")
                .orElseThrow().getStacks().setStackInSlot(0, stack);
        }

        static void run(ServerPlayer player, ItemStack terminal, ItemStack spare) {
            var slots = CuriosApi.getCuriosInventory(player).resolve().orElseThrow().getStacksHandler("pinkki").orElseThrow().getStacks();
            double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
            double attack = player.getAttributeValue(Attributes.ATTACK_SPEED);
            player.getAttribute(Attributes.ARMOR).setBaseValue(25);
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            check(slots.isItemValid(0, terminal), "粉饰 slot");
            slots.setStackInSlot(0, terminal);
            AccessoryProbe.CuriosChecks.tick(player);
            check(!slots.isItemValid(1, spare), "duplicate terminal allowed");
            check(GarrisonTerminal.preferred(player) == terminal, "equipped priority");
            GarrisonTerminal.openPreferred(player);
            check(player.containerMenu instanceof TerminalMenu view && view.layers(Covenant.SWIFTNESS) == 980, "shortcut equipped target");
            player.closeContainer();
            use(player, Covenant.SWIFTNESS, 30);
            check(player.getMainHandItem().getCount() == 11, "partial use");
            use(player, Covenant.DEXTERITY, 30);
            Covenant.FORTITUDE.deposit(terminal, 300);
            AccessoryProbe.CuriosChecks.tick(player);
            near(player.getAttributeValue(Attributes.MOVEMENT_SPEED), speed * 1.999, "live speed");
            near(player.getAttributeValue(Attributes.ATTACK_SPEED), attack * 1.03, "live attack");
            near(player.getMaxHealth(), 26, "health bonus");
            near(player.getHealth(), 20, "no free healing");
            player.setHealth(25);
            Covenant.FORTITUDE.setActive(terminal, false);
            Covenant.SUPPORT.deposit(terminal, 300);
            AccessoryProbe.CuriosChecks.tick(player);
            tickHealing(player);
            near(player.getHealth(), 20, "clamped health");
            near(player.getAttributeValue(Attributes.ARMOR), 30, "armor cap");

            Covenant.HARMONY.deposit(terminal, 1);
            Covenant.CONVERGENCE.deposit(terminal, 30);
            player.setHealth(10);
            for (int i = 0; i < 199; i++) tickHealing(player);
            near(player.getHealth(), 10, "early heal");
            tickHealing(player);
            near(player.getHealth(), 13, "200 tick heal");
            player.setHealth(19);
            for (int i = 0; i < 200; i++) tickHealing(player);
            near(player.getHealth(), 20, "heal max");
            combat(player, terminal);
            phaseTwo(player, terminal);
            slots.setStackInSlot(0, ItemStack.EMPTY);
            AccessoryProbe.CuriosChecks.tick(player);
            near(player.getAttributeValue(Attributes.MOVEMENT_SPEED), speed, "removed speed");
            near(player.getAttributeValue(Attributes.ATTACK_SPEED), attack, "removed attack");
            near(player.getAttributeValue(Attributes.ARMOR), 25, "removed armor");
            player.setHealth(10);
            for (int i = 0; i < 200; i++) tickHealing(player);
            near(player.getHealth(), 10, "removed heal");
            slots.setStackInSlot(0, terminal);
            AccessoryProbe.CuriosChecks.tick(player);
            near(player.getAttributeValue(Attributes.MOVEMENT_SPEED), speed * 2.1988, "re-equipped speed");
        }
    }

    private static void tickHealing(ServerPlayer player) {
        CovenantEffects.onPlayerTick(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, player));
    }

    private static void combat(ServerPlayer player, ItemStack terminal) {
        var level = player.serverLevel();
        var target = EntityType.COW.create(level);
        var melee = player.damageSources().playerAttack(player);
        var arrow = player.damageSources().arrow(new Arrow(level, player), player);
        var thrown = player.damageSources().thrown(EntityType.SNOWBALL.create(level), player);
        var wolf = EntityType.WOLF.create(level);
        wolf.tame(player);
        var bite = player.damageSources().mobAttack(wolf);
        long yes = seedFor(true), no = seedFor(false);
        for (var source : new DamageSource[]{melee, arrow, thrown}) {
            var event = new LivingHurtEvent(target, source, 10);
            MinecraftForge.EVENT_BUS.post(event);
            near(event.getAmount(), 10, "zero layers");
        }
        Covenant.FORESIGHT.deposit(terminal, 300);
        Covenant.PRECISION.deposit(terminal, 300);
        Covenant.MIRACLE.deposit(terminal, 300);
        for (boolean hit : new boolean[]{true, false}) {
            for (var source : new DamageSource[]{melee, arrow, thrown, bite}) {
                player.getRandom().setSeed(hit ? yes : no);
                var hurt = new LivingHurtEvent(target, source, 10);
                MinecraftForge.EVENT_BUS.post(hurt);
                int base = source == arrow || source == thrown ? 13 : 10;
                near(hurt.getAmount(), base * (hit && source != bite ? 2 : 1), "combat " + source);
                player.getRandom().setSeed(hit ? yes : no);
                var items = new ArrayList<ItemEntity>();
                MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(target, source, items, 0, true));
                check(items.size() == (hit && source != bite ? 1 : 0), "last hit drop " + source);
                if (!items.isEmpty()) check(items.get(0).getItem().is(PinkOreContent.INGOT.get())
                    && items.get(0).getItem().getCount() == 1, "single ingot");
            }
        }
        System.out.println("ACCESSORY terminal: speed, attack, armor cap, healing, precision, miracle and foresight PASS");
    }

    private static void phaseTwo(ServerPlayer player, ItemStack terminal) {
        Covenant.CONVERGENCE.setActive(terminal, false);
        Covenant.SUPPORT.setActive(terminal, false);
        Covenant.MASTERY.deposit(terminal, 2);
        Covenant.ASSAULT.deposit(terminal, 500);
        Covenant.DEFENSE.deposit(terminal, 1);
        var cow = EntityType.COW.create(player.level());
        for (boolean miracle : new boolean[]{true, false}) {
            player.getRandom().setSeed(seedFor(miracle));
            var hit = new LivingHurtEvent(cow, player.damageSources().playerAttack(player), 100);
            CovenantEffects.onHurt(hit);
            near(hit.getAmount(), miracle ? 360 : 180, "mastery + defense");
        }
        var fall = new LivingHurtEvent(player, player.damageSources().fall(), 10);
        CovenantEffects.onHurt(fall);
        near(fall.getAmount(), 8, "environmental defense");
        Covenant.INVESTOR.deposit(terminal, 99);
        use(player, Covenant.INVESTOR, 1);
        check(Covenant.INVESTOR.layers(terminal) == 100, "threshold");
        var villager = EntityType.VILLAGER.create(player.level());
        villager.setVillagerData(villager.getVillagerData().setProfession(net.minecraft.world.entity.npc.VillagerProfession.FARMER));
        var offer = new net.minecraft.world.item.trading.MerchantOffer(new ItemStack(Items.EMERALD, 40),
            new ItemStack(Items.BOOK, 5), new ItemStack(Items.APPLE), 10, 1, 0.05F);
        villager.getOffers().clear();
        villager.getOffers().add(offer);
        villager.interact(player, InteractionHand.MAIN_HAND);
        check(offer.getCostA().getCount() == 1 && offer.getCostB().getCount() == 5, "investor price");
        player.closeContainer();
        check(offer.getCostA().getCount() == 40, "price reset");
        Covenant.INVESTOR.deposit(terminal, 899);
        Covenant.ARCANE.deposit(terminal, 989);
        player.getRandom().setSeed(seedFor(true));
        use(player, Covenant.ARCANE, 20);
        check(player.getMainHandItem().getCount() == 15 && Covenant.ARCANE.layers(terminal) == 999, "double deposit");
        Covenant.DEFENSE.setActive(terminal, false);
        Covenant.DEFIANCE.deposit(terminal, 999);
        check(!CovenantEffects.preventDeath(player, player.damageSources().fellOutOfWorld()), "void excluded");
        // ServerPlayer ignores ordinary damage during the first 60 ticks.
        for (int i = 0; i < 65; i++) player.tick();
        check(Covenant.DEFIANCE.activeLayers(terminal) == 999, "defiance equipped");
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        player.getRandom().setSeed(seedFor(true));
        check(player.hurt(player.damageSources().generic(), 500), "fatal hit accepted");
        check(player.getHealth() == 1 && player.getOffhandItem().is(Items.TOTEM_OF_UNDYING), "defiance first");
        Covenant.DEFIANCE.setActive(terminal, false);
        Covenant.DEFIANCE.setActive(terminal, true);
        var other = GarrisonContent.TERMINAL.get().getDefaultInstance();
        Covenant.DEFIANCE.deposit(other, 999);
        Equipped.swap(player, other);
        check(GarrisonTerminal.equipped(player) == other, "swap terminal during cooldown");
        player.invulnerableTime = 0;
        check(player.hurt(player.damageSources().generic(), 500), "fatal hit accepted");
        check(player.isAlive() && player.getOffhandItem().isEmpty(), "cooldown falls back to totem");
        Equipped.swap(player, terminal);
        player.removeAllEffects();
        System.out.println("ACCESSORY phase two: damage, trades, overflow, defiance before totem PASS");
    }

    private static long seedFor(boolean success) {
        for (long seed = 0; seed < 1000; seed++) {
            if ((RandomSource.create(seed).nextInt(1000) < 300) == success) return seed;
        }
        throw new AssertionError("missing deterministic roll");
    }
}
