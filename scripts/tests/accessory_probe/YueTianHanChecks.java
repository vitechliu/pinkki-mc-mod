package pinkkicore.test;

import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.entity.YueTianHan;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import java.io.File;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import top.theillusivec4.curios.api.CuriosApi;

import static pinkkicore.test.AccessoryProbe.check;

final class YueTianHanChecks {
    private static final BlockPos FLOOR = new BlockPos(40, 225, 40);
    private static final File SAVED_ID = new File("yue-tian-han.dat");
    private static final String NODE = "special/yue_tian_han";

    private static ServerPlayer victim(ServerLevel level) {
        var p = AccessoryProbe.player(level);
        level.addNewPlayer(p);
        for (int i = 0; i < 65; i++) p.tick();
        p.moveTo(Vec3.atBottomCenterOf(FLOOR.above()));
        return p;
    }

    private static YueTianHan mob(ServerLevel level) {
        var mob = ModEntities.YUE_TIAN_HAN.get().create(level);
        mob.moveTo(Vec3.atBottomCenterOf(FLOOR.above()));
        level.addFreshEntity(mob);
        return mob;
    }

    private static void contact(YueTianHan mob, ServerPlayer p, int ticks) {
        mob.tickCount += ticks;
        p.invulnerableTime = 0;
        p.setHealth(p.getMaxHealth());
        mob.moveTo(p.position());
        mob.setDeltaMovement(Vec3.ZERO);
        mob.aiStep();
    }

    static void run(ServerLevel level) throws java.io.IOException {
        level.setBlockAndUpdate(FLOOR, Blocks.STONE.defaultBlockState());
        var p = victim(level);
        var other = victim(level);
        var first = mob(level);
        var baby = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        baby.setBaby(true);
        check(first.isBaby() && first.getMaxHealth() == baby.getMaxHealth() && first.getBbHeight() == baby.getBbHeight()
            && first.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
            == baby.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED), "baby template");
        contact(first, p, 0);
        check(p.getHealth() < p.getMaxHealth() && other.getHealth() < other.getMaxHealth(), "independent contacts");
        contact(first, p, 19);
        check(p.getHealth() == p.getMaxHealth(), "cooldown before tick 20");
        contact(first, p, 1);
        check(p.getHealth() < p.getMaxHealth() && !AdvancementChecks.done(p, NODE), "cooldown end or empty advancement");
        first.discard();
        level.removePlayerImmediately(other, Entity.RemovalReason.DISCARDED);

        if (ModList.get().isLoaded("curios")) Slots.checkImmunity(level, p);
        var bag = p.getInventory();
        bag.setItem(1, new ItemStack(Items.EMERALD, 8));
        bag.setItem(9, new ItemStack(Items.DIAMOND, 8));
        bag.setItem(0, new ItemStack(Items.TORCH, 32));
        boolean both = false;
        for (int n = 0; n < 512 && !both; n++) {
            var candidate = mob(level);
            int diamonds = bag.getItem(9).getCount();
            int torches = bag.getItem(0).getCount();
            contact(candidate, p, 0);
            both = diamonds - bag.getItem(9).getCount() == 1 && torches - bag.getItem(0).getCount() == 1;
            if (both) {
                for (int i = 0; i < 40; i++) contact(candidate, p, 20);
                check(bag.getItem(9).getCount() == 7 && bag.getItem(0).getCount() < 31, "second theft or disabled disarm");
            } else {
                bag.setItem(9, new ItemStack(Items.DIAMOND, 8));
                bag.setItem(0, new ItemStack(Items.TORCH, 32));
            }
            candidate.discard();
        }
        check(both && AdvancementChecks.done(p, NODE) && bag.getItem(1).getCount() == 8, "both effects or hotbar theft");
        level.removePlayerImmediately(p, Entity.RemovalReason.DISCARDED);

        // Separate players establish that each effect can independently award the advancement.
        var disarmed = victim(level);
        disarmed.getInventory().setItem(0, new ItemStack(Items.TORCH));
        var thief = mob(level);
        for (int i = 0; i < 160 && !disarmed.getMainHandItem().isEmpty(); i++) contact(thief, disarmed, 20);
        check(disarmed.getMainHandItem().isEmpty() && AdvancementChecks.done(disarmed, NODE), "disarm-only advancement");
        level.removePlayerImmediately(disarmed, Entity.RemovalReason.DISCARDED);

        var robbed = victim(level);
        robbed.getInventory().setItem(35, keepsake());
        for (int i = 0; i < 160 && !robbed.getInventory().getItem(35).isEmpty(); i++) contact(thief, robbed, 20);
        check(robbed.getInventory().getItem(35).isEmpty() && thief.isPersistenceRequired()
            && AdvancementChecks.done(robbed, NODE), "theft-only advancement and persistence");
        level.removePlayerImmediately(robbed, Entity.RemovalReason.DISCARDED);
        if ("prepare".equals(System.getProperty("pinkki.catProbe"))) {
            thief.setNoAi(true);
            thief.setInvulnerable(true);
            thief.setNoGravity(true);
            thief.moveTo(Vec3.atBottomCenterOf(FLOOR.above()));
            level.setChunkForced(FLOOR.getX() >> 4, FLOOR.getZ() >> 4, true);
            var save = new CompoundTag();
            save.putUUID("Thief", thief.getUUID());
            NbtIo.writeCompressed(save, SAVED_ID);
        } else {
            dropAndCheck(thief);
        }
        recipe(level);
        System.out.println("ACCESSORY Yue Tian Han: two players, cooldown, independent effects, advancements, one item, slots and recipe PASS");
    }

    private static ItemStack keepsake() {
        var tool = new ItemStack(Items.IRON_PICKAXE);
        tool.setDamageValue(17);
        tool.setHoverName(Component.literal("失物"));
        tool.enchant(Enchantments.UNBREAKING, 2);
        return tool;
    }

    static void afterRestart(ServerLevel level) throws java.io.IOException {
        var id = NbtIo.readCompressed(SAVED_ID).getUUID("Thief");
        check(level.getEntity(id) instanceof YueTianHan, "saved thief did not reload");
        dropAndCheck((YueTianHan) level.getEntity(id));
        level.setChunkForced(FLOOR.getX() >> 4, FLOOR.getZ() >> 4, false);
        System.out.println("ACCESSORY Yue Tian Han: same thief after server restart, original tool and 1-3 skewers PASS");
    }

    private static void dropAndCheck(YueTianHan thief) {
        thief.die(thief.damageSources().generic());
        var area = thief.getBoundingBox().inflate(5);
        var tools = thief.level().getEntitiesOfClass(ItemEntity.class, area, item -> ItemStack.matches(item.getItem(), keepsake()));
        var skewers = thief.level().getEntitiesOfClass(ItemEntity.class, area, item -> item.getItem().is(ModItems.CHUAN_ZI.get()));
        int count = skewers.stream().mapToInt(item -> item.getItem().getCount()).sum();
        check(tools.size() == 1 && count >= 1 && count <= 3, "death drops/keepsake data");
    }

    private static void recipe(ServerLevel level) {
        var recipe = (CraftingRecipe)level.getRecipeManager().byKey(new ResourceLocation("pinkkicore","counter_bracelet")).orElseThrow();
        var grid = new TransientCraftingContainer(new AbstractContainerMenu(null, -1) {
            public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
            public boolean stillValid(Player p) { return true; }
        }, 3, 3);
        for (int i : new int[]{1,3,5,7}) grid.setItem(i, new ItemStack(PinkOreContent.INGOT.get()));
        grid.setItem(4, new ItemStack(ModItems.CHUAN_ZI.get()));
        check(recipe.matches(grid, level) && recipe.assemble(grid, level.registryAccess()).is(ModItems.COUNTER_BRACELET.get()), "bracelet recipe");
    }

    private static class Slots {
        static void checkImmunity(ServerLevel level, ServerPlayer player) {
            var inventory = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
            for (var slot : new String[]{"pinkki", "bracelet"}) {
                var stacks = inventory.getStacksHandler(slot).orElseThrow().getStacks();
                var bracelet = new ItemStack(ModItems.COUNTER_BRACELET.get());
                check(stacks.getSlots() == (slot.equals("pinkki") ? 4 : 1) && stacks.isItemValid(0, bracelet), "slots: " + slot);
                stacks.setStackInSlot(0, bracelet);
                player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 8));
                player.getInventory().setItem(0, new ItemStack(Items.TORCH, 32));
                var thief = mob(level);
                for (int i = 0; i < 64; i++) contact(thief, player, 20);
                check(player.getHealth() < player.getMaxHealth() && player.getMainHandItem().getCount() == 32
                    && player.getInventory().getItem(9).getCount() == 8 && !AdvancementChecks.done(player, NODE), "immunity: " + slot);
                stacks.setStackInSlot(0, ItemStack.EMPTY);
                thief.discard();
            }
            player.getInventory().setItem(2, new ItemStack(ModItems.COUNTER_BRACELET.get()));
        }
    }
}
