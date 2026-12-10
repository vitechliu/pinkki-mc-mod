package io.github.vitech.pinkkicore.test;

import io.github.vitech.pinkkicore.forge.sunseed.*;
import io.github.vitech.pinkkicore.forge.ore.PinkOreContent;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.common.MinecraftForge;

import static io.github.vitech.pinkkicore.test.GalgameProbe.require;

final class SunseedChecks {
    private static final BlockPos CENTER = new BlockPos(8, 208, 8);

    static void run(ServerLevel level) {
        ritual(level);
        cropsAndTrees(level);
        merchant(level);
        naturalSpawn(level);
        System.out.println("GALGAME_PROBE Sunseed timed ritual, serialized reload, competing claims, crops, trees and trades PASS");
    }
    private static void use(ServerLevel level, BlockPos pos, ServerPlayer player) {
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        level.getBlockState(pos).use(level, player, InteractionHand.MAIN_HAND, hit);
    }
    private static RitualStand stand(ServerLevel level, BlockPos pos) {
        return (RitualStand)level.getBlockEntity(pos);
    }
    private static BlockPos post(int index) {
        int[] offset = RitualStand.RING[index];
        return CENTER.offset(offset[0], 0, offset[1]);
    }
    private static void advance(ServerLevel level, int ticks) {
        var state = level.getBlockState(CENTER);
        var ticker = state.getTicker(level, Sunseed.STAND.get());
        for (int i=0;i<ticks;i++) ticker.tick(level, CENTER, state, stand(level,CENTER));
    }
    private static void ritual(ServerLevel level) {
        var first = GalgameProbe.player(level);
        var second = GalgameProbe.player(level);
        first.initInventoryMenu();
        level.setBlockAndUpdate(CENTER, Sunseed.SHRINE.get().defaultBlockState());
        for (int i=0;i<8;i++) {
            level.setBlockAndUpdate(post(i), Sunseed.POST.get().defaultBlockState());
            first.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i % 2 == 0 ? Sunseed.LOCI.get() : PinkOreContent.INGOT.get()));
            use(level,post(i),first);
        }
        advance(level,64);
        require(stand(level,CENTER).displayed().isEmpty(), "ritual auto-started");
        use(level,CENTER,first);
        use(level,CENTER,second);
        advance(level,14);
        level.removeBlock(post(7),false);
        advance(level,60);
        require(stand(level,CENTER).displayed().isEmpty() && stand(level,post(0)).displayed().is(Sunseed.LOCI.get()),"interrupted ritual consumed materials");
        level.setBlockAndUpdate(post(7),Sunseed.POST.get().defaultBlockState());
        use(level,CENTER,first);
        require(stand(level,CENTER).saveWithoutMetadata().getCompound("Pending").isEmpty()
            || ItemStack.of(stand(level,CENTER).saveWithoutMetadata().getCompound("Pending")).isEmpty(),"empty post started");
        first.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(PinkOreContent.INGOT.get()));
        use(level,post(7),first);
        use(level,CENTER,first);
        advance(level,25);
        var saved = stand(level,CENTER).saveWithoutMetadata();
        var restored = new RitualStand(CENTER,level.getBlockState(CENTER));
        restored.load(saved);
        level.setBlockEntity(restored);
        advance(level,34);
        require(stand(level,CENTER).displayed().isEmpty(),"early soul after reload");
        advance(level,1);
        require(stand(level,CENTER).displayed().is(Sunseed.SOUL.get()),"missing stored soul");
        for(int i=0;i<8;i++) require(stand(level,post(i)).displayed().isEmpty(),"uncleared post");
        for (int i=0;i<36;i++) first.getInventory().setItem(i,new ItemStack(Items.STONE,64));
        // Empty main hand is itself a free slot. Use a different claimant next.
        first.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
        use(level,CENTER,first);
        use(level,CENTER,second);
        require(first.getInventory().countItem(Sunseed.SOUL.get())==1 && second.getInventory().countItem(Sunseed.SOUL.get())==0,
            "shared output duplicated");
        first.inventoryMenu.broadcastChanges();
        var progress = level.getServer().getAdvancements().getAdvancement(Sunseed.id("adventure/sunavalon_soul"));
        require(progress != null && first.getAdvancements().getOrStartProgress(progress).isDone(),"soul advancement");
    }
    private static void cropsAndTrees(ServerLevel level) {
        BlockState mature = Sunseed.CROP.get().defaultBlockState().setValue(CropBlock.AGE,7);
        int[] count = new int[4];
        Item[] products = {ModItems.GUABA.get(),Sunseed.LOCI.get(),Sunseed.GUABA.sapling().get().asItem(),Sunseed.TWIN.get()};
        int extras = 0;
        for (int i=0;i<1500;i++) {
            int seeds=0, main=0;
            for (ItemStack stack : Block.getDrops(mature,level,CENTER,null)) {
                if(stack.is(Sunseed.SEEDS.get())) seeds+=stack.getCount();
                for(int j=0;j<4;j++) if(stack.is(products[j])) {count[j]++;main+=stack.getCount();}
            }
            require((seeds==1 || seeds==2) && main==1,"mature crop loot cardinality");
            extras+=seeds-1;
        }
        require(extras>180 && extras<420 && count[0]>580 && count[1]>320 && count[2]>75 && count[3]>75,"crop distribution");
        int grassSeeds = 0;
        for (int i=0;i<512;i++) for (var drop : Block.getDrops(Blocks.GRASS.defaultBlockState(),level,CENTER,null))
            if (drop.is(Sunseed.SEEDS.get())) grassSeeds++;
        require(grassSeeds > 0, "grass has no seed drops");
        var p = CENTER.offset(12,0,0);
        for (var tree : new Sunseed.Tree[]{Sunseed.GUABA,Sunseed.MOTHER}) {
            var sapling=tree.sapling().get();
            level.setBlockAndUpdate(p.below(),Blocks.DIRT.defaultBlockState());
            level.setBlockAndUpdate(p,sapling.defaultBlockState().setValue(SaplingBlock.STAGE,1));
            ((SaplingBlock)sapling).advanceTree(level,p,level.getBlockState(p),RandomSource.create(38));
            require(level.getBlockState(p).is(tree.log().get()),"sapling failed to grow "+sapling);
            p=p.offset(15,0,0);
        }
        var randomTrees=level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE);
        require(randomTrees.containsKey(Sunseed.id("guaba_sunavalon")) && !randomTrees.containsKey(Sunseed.id("sunavalon_mother")), "worldgen keys");
        var player=GalgameProbe.player(level);
        level.setBlockAndUpdate(p.below(),Blocks.DIRT.defaultBlockState());
        level.setBlockAndUpdate(p,Sunseed.GUABA.sapling().get().defaultBlockState());
        player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Sunseed.SOUL.get()));
        var hit=new BlockHitResult(Vec3.atCenterOf(p),Direction.UP,p,false);
        MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player,InteractionHand.MAIN_HAND,p,hit));
        require(level.getBlockState(p).is(Sunseed.MOTHER.sapling().get()) && player.getMainHandItem().isEmpty(),"awaken sapling");
        GalgameProbe.recipe(level,Sunseed.MOTHER.sapling().get().asItem(),"sunavalon_mother_sapling",Sunseed.SOUL.get(),Sunseed.GUABA.sapling().get().asItem());
        int souls=0;
        for(int i=0;i<512;i++) for(var drop:Block.getDrops(Sunseed.MOTHER.leaves().get().defaultBlockState(),level,p,null)) if(drop.is(Sunseed.SOUL.get())) souls++;
        require(souls>170 && souls<340,"mother leaf drops");
    }
    private static void merchant(ServerLevel world) {
        var a=Sunseed.SPECTER.get().create(world);
        var b=Sunseed.SPECTER.get().create(world);
        a.moveTo(CENTER,0,0); b.moveTo(CENTER.east(5),0,0);
        a.aiStep(); b.aiStep();
        var home=b.getRestrictCenter();
        require(!a.getRestrictCenter().equals(home),"independent homes");
        require(a.getOffers().size()==5,"five trades");
        int[] prices={5,1,3,5,1};
        Item[] results={Sunseed.GUABA.sapling().get().asItem(),Sunseed.SEEDS.get(),ModItems.THUNDER_GUABA.get(),ModItems.NIUMO.get(),Items.AMETHYST_BLOCK};
        for(int i=0;i<5;i++) {
            var trade=a.getOffers().get(i);
            require(trade.getCostA().is(i==4 ? Sunseed.TWIN.get():PinkOreContent.INGOT.get()) && trade.getCostA().getCount()==prices[i]
                && trade.getResult().is(results[i]) && trade.getResult().getCount()==(i==4?2:1),"trade "+i);
        }
        require(world.addFreshEntity(a) && world.addFreshEntity(b), "merchant spawn fixtures");
        a.kill();
        require(b.isAlive(), "death affected another merchant");
        var restored=Sunseed.SPECTER.get().create(world);
        restored.load(b.saveWithoutId(new CompoundTag()));
        require(restored.getRestrictCenter().equals(home) && restored.isPersistenceRequired(),"merchant home after reload");
        a.discard();
        b.discard();
    }

    private static void naturalSpawn(ServerLevel world) {
        var clock = world.getServer().getWorldData().overworldData();
        long previousTime = world.getGameTime();
        var rule = world.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING);
        boolean previousRule = rule.get();
        var player = GalgameProbe.player(world);
        var region = new AABB(-1000,world.getMinBuildHeight(),-1000,1001,world.getMaxBuildHeight(),1001);
        var event = new net.minecraftforge.event.TickEvent.LevelTickEvent(net.minecraftforge.fml.LogicalSide.SERVER,
            net.minecraftforge.event.TickEvent.Phase.END,world,()->true);
        try {
            clock.setGameTime(24000);
            rule.set(true,world.getServer());
            require(world.addFreshEntity(player), "natural spawning player fixture");
            int initial = world.getEntitiesOfClass(Specter.class,region).size();
            player.setPos(1010,90,0);
            for(int i=0;i<6000;i++) SunEvents.spawn(event);
            require(world.getEntitiesOfClass(Specter.class,region).size()==initial,"outside-radius player created trader");
            player.setPos(8,90,8);
            world.random.setSeed(98531);
            for(int i=0;i<18000;i++) SunEvents.spawn(event);
            var merchants = world.getEntitiesOfClass(Specter.class,region);
            require(merchants.size()>=initial+2,"natural generation while existing merchants live");
            for(var merchant:merchants) require(Math.hypot(merchant.getBlockX(),merchant.getBlockZ())<=1000,"trader outside radius");
            System.out.println("GALGAME_PROBE natural Specter interval rolls added "+(merchants.size()-initial));
        } finally {
            world.getEntitiesOfClass(Specter.class,region).forEach(net.minecraft.world.entity.Entity::discard);
            world.removePlayerImmediately(player,net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            rule.set(previousRule,world.getServer());
            clock.setGameTime(previousTime);
        }
    }

    static void equipment(ServerLevel level, ItemStack gear, EquipmentSlot slot) {
        var player = GalgameProbe.player(level);
        var ground=player.blockPosition().below();
        level.setBlockAndUpdate(ground,Blocks.GRASS_BLOCK.defaultBlockState());
        player.setItemSlot(slot,gear);
        GalgameProbe.tick(player);
        require(player.hasEffect(Sunseed.BLESSING.get()),"equipped blessing "+gear);
        for(var source: new net.minecraft.world.damagesource.DamageSource[]{level.damageSources().fall(),level.damageSources().inFire(),level.damageSources().mobAttack(player)}) {
            var hit=new LivingDamageEvent(player,source,10);
            MinecraftForge.EVENT_BUS.post(hit);
            GalgameProbe.near(hit.getAmount(),4,"blessed damage "+gear);
        }
        for (Block block : new Block[]{Blocks.DIRT_PATH, Blocks.MOSS_BLOCK, Blocks.MOSS_CARPET, Blocks.CRIMSON_NYLIUM}) {
            level.setBlockAndUpdate(ground.below(),Blocks.DIRT.defaultBlockState());
            level.setBlockAndUpdate(ground, block.defaultBlockState());
            double top = block.defaultBlockState().getCollisionShape(level,ground).max(Direction.Axis.Y);
            player.setPos(ground.getX()+0.5,ground.getY()+top,ground.getZ()+0.5);
            var grounded = new LivingDamageEvent(player,level.damageSources().fall(),10);
            MinecraftForge.EVENT_BUS.post(grounded);
            GalgameProbe.near(grounded.getAmount(),4,"ground "+block);
        }
        player.setPos(ground.getX()+0.5,ground.getY()+1,ground.getZ()+0.5);
        level.setBlockAndUpdate(ground,Sunseed.MOTHER.leaves().get().defaultBlockState());
        var hit=new LivingDamageEvent(player,level.damageSources().fall(),10);
        MinecraftForge.EVENT_BUS.post(hit);
        GalgameProbe.near(hit.getAmount(),10,"tree canopy");
        if (net.minecraftforge.fml.ModList.get().isLoaded("curios")) {
            var curio=top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).resolve().orElseThrow();
            curio.getStacksHandler("pinkki").orElseThrow().getStacks().setStackInSlot(0,new ItemStack(Sunseed.GREAVES.get()));
            var protectedHit=new LivingDamageEvent(player,level.damageSources().fall(),10);
            MinecraftForge.EVENT_BUS.post(protectedHit);
            GalgameProbe.near(protectedHit.getAmount(),4,"greaves on tree canopy");
        }
        player.setItemSlot(slot,ItemStack.EMPTY);
        GalgameProbe.tick(player);
        require(!player.hasEffect(Sunseed.BLESSING.get()),"greaves alone or removed gear");
        level.setBlockAndUpdate(ground,Blocks.STONE.defaultBlockState());
        System.out.println("GALGAME_PROBE Sunavalon gear "+gear+" "+slot+" PASS");
    }
}
