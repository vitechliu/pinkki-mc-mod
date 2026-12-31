package pinkkicore.test;

import com.mojang.authlib.GameProfile;
import io.github.vitech.pinkkicore.forge.effect.*;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import java.util.UUID;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.*;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.CuriosApi;

@Mod("pinkkicore_accessory_probe")
public final class AccessoryProbe {
    public AccessoryProbe() { MinecraftForge.EVENT_BUS.addListener(this::started); }
    static void check(boolean value, String message) { if (!value) throw new AssertionError(message); }
    private void started(ServerStartedEvent event) {
        try {
            var level = event.getServer().overworld();
            String phase = System.getProperty("pinkki.catProbe", "");
            if (phase.equals("garrison") || phase.equals("garrison-restore")) {
                if (phase.equals("garrison")) GarrisonChecks.run(level);
                else GarrisonChecks.restore(level);
                System.out.println("ACCESSORY_PROBE PASS");
                return;
            }
            if ("restore".equals(System.getProperty("pinkki.catProbe"))) {
                CatPursuitChecks.verifyRestart(level);
                return;
            }
            if ("white-saint".equals(System.getProperty("pinkki.catProbe"))) {
                WhiteSaintChecks.run(level);
                System.out.println("ACCESSORY_PROBE PASS");
                return;
            }
            if ("hammer-snake".equals(System.getProperty("pinkki.catProbe"))) {
                HammerSnakeChecks.run(level);
                System.out.println("ACCESSORY_PROBE PASS");
                return;
            }
            RainAndClawChecks.run(level);
            if (ModList.get().isLoaded("curios")) RainAndClawChecks.checkReaction(level);
            if ("rain-and-claw".equals(System.getProperty("pinkki.catProbe"))) {
                System.out.println("ACCESSORY_PROBE PASS");
                return;
            }
            var player = player(level);
            for (String id : new String[]{"guaba_hood", "pink_blessing"}) {
                var recipe = level.getRecipeManager().byKey(new ResourceLocation("pinkkicore", id)).orElseThrow();
                check(recipe.getResultItem(level.registryAccess()).getCount() == 1, "recipe count");
                var menu = new AbstractContainerMenu(null, -1) {
                    public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
                    public boolean stillValid(Player p) { return true; }
                };
                var grid = new TransientCraftingContainer(menu, 3, 3);
                var ingot = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("pinkkicore", "pink_ingot"));
                for (int i : id.equals("guaba_hood") ? new int[]{0,2,3,5} : new int[]{1,3,5,7}) grid.setItem(i, new ItemStack(ingot));
                if (id.equals("guaba_hood")) grid.setItem(1,new ItemStack(ModItems.GUABA.get()));
                check(((net.minecraft.world.item.crafting.CraftingRecipe)recipe).matches(grid,level), "recipe layout " + id);
                grid.setItem(4,new ItemStack(ingot));
                check(!((net.minecraft.world.item.crafting.CraftingRecipe)recipe).matches(grid,level), "extra ingredient accepted");
            }
            var statue = io.github.vitech.pinkkicore.forge.curses.WuStatue.ITEM.get();
            var recipe = (net.minecraft.world.item.crafting.CraftingRecipe) level.getRecipeManager()
                .byKey(new ResourceLocation("pinkkicore", "wu_statue")).orElseThrow();
            var recipeGrid = new TransientCraftingContainer(player.inventoryMenu, 3, 3);
            for (int i = 0; i < 9; i++) recipeGrid.setItem(i, new ItemStack(i == 4 ? net.minecraft.world.item.Items.EMERALD_BLOCK
                : io.github.vitech.pinkkicore.forge.ore.PinkOreContent.BLOCK_ITEM.get()));
            check(recipe.matches(recipeGrid, level) && recipe.getResultItem(level.registryAccess()).is(statue), "statue recipe");
            recipeGrid.setItem(4, ItemStack.EMPTY);
            check(!recipe.matches(recipeGrid, level), "statue missing center");
            for (var ring : java.util.List.of(ModItems.WU_RING.get(), ModItems.RING_OF_FIVE_CURSES.get())) {
                check(ring.getMaxStackSize() == 1 && level.getRecipeManager().getRecipes().stream().noneMatch(
                    entry -> entry.getResultItem(level.registryAccess()).is(ring)), "ring recipe or size");
            }
            ParasolChecks.run(level);
            YueTianHanChecks.run(level);
            AdvancementChecks.run(level);
            CatPursuitChecks.run(level);
            HammerSnakeChecks.run(level);
            check(new ItemStack(ModItems.RING_OF_FIVE_CURSES.get()).getMaxStackSize() == 1, "ring stack size");
            if (ModList.get().isLoaded("curios")) {
                CuriosChecks.run(player);
                CatPursuitChecks.withCurios(level);
                FiveCursesChecks.run(level);
            }
            else {
                MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent(player));
                check(!player.getInventory().contains(new ItemStack(ModItems.RING_OF_FIVE_CURSES.get())), "ring given without Curios");
                check(!player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG)
                    .getBoolean("pinkkicore:five_curses_ring_granted"), "grant consumed without Curios");
                check(player.getInventory().countItem(ModItems.WU_RING.get()) == 0
                    && !io.github.vitech.pinkkicore.forge.curses.CurseProgress.wearing(player), "new ring without Curios");
                var menu = new io.github.vitech.pinkkicore.forge.curses.WuStatueMenu(1, player, player.blockPosition());
                check(!menu.wearing() && !menu.clickMenuButton(player, 0), "missing Curios statue");
                check(new ItemStack(ModItems.GUABA_HOOD.get()).getMaxStackSize()==1,"hood size");
                check(player.addEffect(new MobEffectInstance(GuabaPotions.GUABA.get(),200)),"no-Curios potion behavior");
                System.out.println("ACCESSORY optional Curios absent + recipes + items PASS");
            }
            if ("prepare".equals(System.getProperty("pinkki.catProbe"))) CatPursuitChecks.prepareRestart(level);
            System.out.println("ACCESSORY_PROBE PASS");
        } catch (Throwable error) { error.printStackTrace(); System.out.println("ACCESSORY_PROBE FAIL " + error); }
    }
    static ServerPlayer player(ServerLevel level) {
        return player(level, UUID.randomUUID());
    }
    static ServerPlayer player(ServerLevel level, UUID id) {
        var player = new ServerPlayer(level.getServer(), level, new GameProfile(id, "Ring" + id.toString().substring(0, 8)));
        var connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        new ServerGamePacketListenerImpl(level.getServer(), connection, player);
        return player;
    }

    // Nested class is never loaded on the absent-Curios path.
    static final class CuriosChecks {
        static void tick(Player player) { MinecraftForge.EVENT_BUS.post(new LivingEvent.LivingTickEvent(player)); }
        static void run(Player player) {
            var inv = CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
            var head = inv.getStacksHandler("head").orElseThrow().getStacks();
            var charm = inv.getStacksHandler("charm").orElseThrow().getStacks();
            check(head.getSlots()==1 && charm.getSlots()==1,"slot sizes");
            var hood = new ItemStack(ModItems.GUABA_HOOD.get());
            var blessing = new ItemStack(ModItems.PINK_BLESSING.get());
            check(head.isItemValid(0,hood) && !head.isItemValid(0,blessing),"head tag validation");
            check(charm.isItemValid(0,blessing) && !charm.isItemValid(0,hood),"charm tag validation");
            player.addEffect(new MobEffectInstance(GuabaPotions.GUABA.get(),200));
            player.addEffect(new MobEffectInstance(GuabaPotions.THUNDER_GUABA.get(),200));
            head.setStackInSlot(0,hood); tick(player);
            check(!player.hasEffect(GuabaPotions.GUABA.get()) && !player.hasEffect(GuabaPotions.THUNDER_GUABA.get()),"old effects survived");
            for (var effect : new MobEffect[]{GuabaPotions.GUABA.get(),GuabaPotions.THUNDER_GUABA.get()}) {
                for (int amp=0;amp<4;amp++) check(!player.addEffect(new MobEffectInstance(effect,200,amp)),"immunity failed");
            }
            check(player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,200)),"unrelated effect blocked");
            head.setStackInSlot(0,ItemStack.EMPTY); tick(player);
            check(player.addEffect(new MobEffectInstance(GuabaPotions.GUABA.get(),200)),"hood removal retained immunity");
            player.removeAllEffects();
            double armor=player.getAttributeValue(Attributes.ARMOR), hp=player.getMaxHealth();
            for(int round=0;round<3;round++) {
                charm.setStackInSlot(0,blessing.copy()); tick(player); tick(player);
                check(player.getAttributeValue(Attributes.ARMOR)==armor+2 && player.getMaxHealth()==hp+2,"passive attributes");
                charm.setStackInSlot(0,ItemStack.EMPTY); tick(player);
                check(player.getAttributeValue(Attributes.ARMOR)==armor && player.getMaxHealth()==hp,"attribute residue");
            }
            System.out.println("ACCESSORY slots + recipes + existing effects + immunity I-IV + unrelated effect + unequip + repeated attributes PASS");
        }
    }
}
