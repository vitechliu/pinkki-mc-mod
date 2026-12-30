package io.github.vitech.pinkkicore.forge.client.guide;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraftforge.registries.ForgeRegistries;

/** Called only if Create is installed. Read the recipes synced by the server. */
final class CreateGuide {
    private static ItemStack machine(String id) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("create", id)));
    }

    static boolean draw(GuideScreen screen, GuiGraphics g, Recipe<?> recipe, RegistryAccess registry, int x, int y) {
        if (recipe instanceof SequencedAssemblyRecipe assembly) {
            screen.label(g, Component.translatable("guide.pinkkicore.assembly", assembly.getLoops()), x, y);
            screen.slot(g, screen.sample(assembly.getIngredient()), x, y + 29);
            int dx = x + 26;
            for (var step : assembly.getSequence()) {
                Recipe<?> operation = step.getRecipe();
                var inputs = operation.getIngredients();
                boolean deploy = inputs.size() > 1;
                screen.slot(g, machine(deploy ? "deployer" : "mechanical_press"), dx, y + 17);
                if (deploy) screen.slot(g, screen.sample(inputs.get(1)), dx, y + 40);
                dx += 23;
            }
            screen.label(g, Component.literal("→"), dx, y + 35);
            screen.slot(g, recipe.getResultItem(registry), dx + 14, y + 29);
            return true;
        }
        if (!(recipe instanceof ProcessingRecipe<?> processing)) return false;
        var key = ForgeRegistries.RECIPE_SERIALIZERS.getKey(recipe.getSerializer());
        if (key == null) return false;
        String label = processing.getRequiredHeat() == HeatCondition.SUPERHEATED ? "superheated" : key.getPath();
        screen.label(g, Component.translatable("guide.pinkkicore." + label), x, y);
        int index = 0;
        for (var input : recipe.getIngredients()) {
            screen.slot(g, screen.sample(input), x + (index % 3) * 22, y + 22 + index / 3 * 22);
            index++;
        }
        screen.label(g, Component.literal("→"), x + 70, y + 31);
        index = 0;
        for (var result : processing.getRollableResults()) {
            int left = x + 86 + (index % 2) * 38;
            int top = y + 17 + (index / 2) * 40;
            screen.slot(g, result.getStack(), left, top);
            if (result.getChance() < 1) {
                String chance = java.math.BigDecimal.valueOf(result.getChance() * 100F).stripTrailingZeros().toPlainString();
                screen.label(g, Component.literal(chance + "%"), left, top + 22);
            }
            index++;
        }
        return true;
    }
}
