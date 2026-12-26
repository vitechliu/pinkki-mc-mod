package pinkkicore.test;

import static pinkkicore.test.PortProbe.*;
import io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent;
import io.github.vitech.pinkkicore.neoforge.garrison.*;
import io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent;
import io.github.vitech.pinkkicore.neoforge.workbench.MachineInput;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;

final class ContentChecks {
    static void run(ServerLevel level) {
        int mobs = 0;
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            var key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!key.getNamespace().equals("pinkkicore") || !(type.create(level) instanceof Mob mob)) continue;
            check(mob.hasCustomName() && mob.isCustomNameVisible(), "default name " + key);
            mob.setCustomName(Component.literal("probe"));
            mob.setCustomNameVisible(false);
            var tag = mob.saveWithoutId(new CompoundTag());
            mob.load(tag);
            check(!mob.isCustomNameVisible() && "probe".equals(mob.getName().getString()), "rename " + key);
            tag.remove("CustomName");
            tag.remove("CustomNameVisible");
            mob.load(tag);
            check(mob.hasCustomName() && mob.isCustomNameVisible(), "old unnamed mob " + key);
            mobs++;
        }
        check(mobs >= 16, "mob count " + mobs);
        pass("localized names, rename, hidden and legacy load on " + mobs + " mobs");
        var terminal = new ItemStack(GarrisonContent.TERMINAL.get());
        for (var covenant : Covenant.values()) covenant.deposit(terminal, 1001);
        var restored = ItemStack.parse(level.registryAccess(), terminal.save(level.registryAccess())).orElseThrow();
        for (var covenant : Covenant.values()) check(covenant.layers(restored) == 999, covenant.id);
        var input = new MachineInput(new ItemStack(PinkOreContent.INGOT.get()));
        var recipe = level.getRecipeManager().getRecipeFor(CompressorContent.RECIPE.get(), input, level).orElseThrow().value();
        check(recipe.inputCount() == 1000 && recipe.assemble(input, level.registryAccess()).is(
            BuiltInRegistries.ITEM.get(id("pink_singularity"))), "compression");
        var zone = level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id("zone")));
        check(zone != null && zone.getChunk(0, 0) != null, "zone generation");
        long structures = level.registryAccess().registryOrThrow(Registries.STRUCTURE).keySet().stream()
            .filter(key -> key.getNamespace().equals("pinkki_core")).count();
        check(structures == 13, "structures " + structures);
        long advancements = level.getServer().getAdvancements().getAllAdvancements().stream()
            .filter(holder -> holder.id().getNamespace().equals("pinkkicore")).count();
        check(advancements >= 55, "advancements " + advancements);
        pass("terminal layers roundtrip, 1000:1 recipe, zone chunk, 13 structures and " + advancements + " advancements");
    }
}
