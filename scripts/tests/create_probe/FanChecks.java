package pinkkicore.test;

import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessing;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate;
import io.github.vitech.pinkkicore.forge.compat.create.NiumoFan;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.niumo.NiumoTable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;
import static pinkkicore.test.CreateProbe.check;

final class FanChecks implements IAirCurrentSource {
    private final ServerLevel level;
    private final AirCurrent air;
    private FanChecks(ServerLevel level) { this.level = level; air = new AirCurrent(this); }
    public Level getAirCurrentWorld() { return level; }
    public AirCurrent getAirCurrent() { return air; }
    public BlockPos getAirCurrentPos() { return new BlockPos(3, 244, 5); }
    public float getSpeed() { return 256; }
    public Direction getAirflowOriginSide() { return Direction.EAST; }
    public Direction getAirFlowDirection() { return Direction.EAST; }
    public boolean isSourceRemoved() { return false; }

    static void run(ServerLevel level, ServerPlayer player) {
        var seq = (SequencedAssemblyRecipe) level.getRecipeManager().byKey(
            new ResourceLocation("pinkkicore:create/niumo_mechanism")).orElseThrow();
        check(seq.getLoops() == 2 && seq.getSequence().size() == 4, "sequence");
        var manager = level.getRecipeManager();
        var alloy = (com.simibubi.create.content.processing.recipe.ProcessingRecipe<?>) manager.byKey(
            new ResourceLocation("pinkkicore:create/niumo_alloy")).orElseThrow();
        check(alloy.getRequiredHeat() == com.simibubi.create.content.processing.recipe.HeatCondition.SUPERHEATED, "superheat");
        var mechanical = (net.minecraft.world.item.crafting.ShapedRecipe) manager.byKey(
            new ResourceLocation("pinkkicore:create/niumato")).orElseThrow();
        check(mechanical.getHeight() == 4 && mechanical.getWidth() == 3 && mechanical.getIngredients().get(7).test(
            new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("pinkkicore:niumo_mechanism")))), "3x4");
        var smith = (net.minecraft.world.item.crafting.SmithingTransformRecipe) manager.byKey(
            new ResourceLocation("pinkkicore:create/niumo_alloy_blade")).orElseThrow();
        var grid = new net.minecraft.world.SimpleContainer(smith.template.getItems()[0], new ItemStack(ModItems.NIUMATO.get()),
            alloy.getRollableResults().get(0).getStack());
        check(smith.matches(grid, level) && smith.assemble(grid, level.registryAccess()).is(NiumoCreate.ALLOY_BLADE.get()), "smithing");
        var fan = new FanChecks(level);
        var pos = fan.getAirCurrentPos().east();
        level.setBlockAndUpdate(pos, NiumoTable.BLOCK.get().defaultBlockState());
        fan.air.rebuild();
        var type = fan.air.getTypeAt(3);
        check(type instanceof NiumoFan && fan.air.maxDistance > 3, "airflow");
        check(FanProcessingType.parse("create:pinkkicore_niumo") == type, "registry");
        var entity = new ItemEntity(level, 6, 244, 5, new ItemStack(ModItems.GUABA.get(), 12));
        for (int i = 0; i < 500 && !FanProcessing.applyProcessing(entity, type); i++) {}
        check(entity.getItem().is(ModItems.NIUMO.get()) && entity.getItem().getCount() == 12, "loose items");
        var belt = new TransportedItemStack(new ItemStack(Items.GOLDEN_APPLE, 10));
        var result = FanProcessing.applyProcessing(belt, level, type);
        for (int i = 0; i < 500 && result.doesNothing(); i++) result = FanProcessing.applyProcessing(belt, level, type);
        var out = result.getOutputs();
        check(out.size() == 2 && out.get(0).stack.is(Items.ENCHANTED_GOLDEN_APPLE) && out.get(0).stack.getCount() == 1
            && out.get(1).stack.is(Items.GOLDEN_APPLE) && out.get(1).stack.getCount() == 2, "belt remainder");
        check(!type.canProcess(out.get(1).stack, level) && !type.canProcess(new ItemStack(Items.BEEF), level)
            && !type.canProcess(new ItemStack(Items.COOKED_BEEF), level), "loop");
        check(type.process(new ItemStack(Items.CHICKEN), level).get(0).is(Items.BEEF)
            && type.process(new ItemStack(Items.COOKED_CHICKEN), level).get(0).is(Items.COOKED_BEEF)
            && type.process(new ItemStack(ModItems.GALGAME_SOUL.get()), level).get(0).is(ModItems.DEMON_SOUL.get()), "conversions");
        var water = PotionUtils.setPotion(new ItemStack(Items.POTION), Potions.WATER);
        var potion = type.process(water, level).get(0);
        check(potion.is(Items.SPLASH_POTION) && PotionUtils.getPotion(potion) == GuabaPotions.NIUMO_SPLASH.get(), "water NBT");
        if (NiumoCreate.connected()) {
            level.setBlockAndUpdate(pos, ForgeRegistries.BLOCKS.getValue(new ResourceLocation("create_connected:empty_fan_catalyst")).defaultBlockState());
            var stack = new ItemStack(NiumoTable.ITEM.get(), 2);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            MinecraftForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, pos,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.EAST, pos, false)));
            check(level.getBlockState(pos).is(NiumoCreate.CATALYST.get()) && stack.getCount() == 1, "catalyst fill");
            fan.air.rebuild();
            check(fan.air.getTypeAt(3) == type && fan.air.maxDistance > 3, "catalyst flow");
        }
        System.out.println("CREATE_PROBE six fan recipes, belt, items, connected=" + NiumoCreate.connected());
    }
}
