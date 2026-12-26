package io.github.vitech.pinkkicore.neoforge.client.jei;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed;
import io.github.vitech.pinkkicore.neoforge.client.GuabaWorkbenchScreen;
import io.github.vitech.pinkkicore.neoforge.client.GuabaChargingScreen;
import io.github.vitech.pinkkicore.neoforge.client.NiumoTableScreen;
import io.github.vitech.pinkkicore.neoforge.client.guide.GuideScreen;
import io.github.vitech.pinkkicore.neoforge.charging.ChargingContent;
import io.github.vitech.pinkkicore.neoforge.niumo.NiumoTable;
import io.github.vitech.pinkkicore.neoforge.workbench.WorkbenchContent;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.handlers.IGlobalGuiHandler;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.handlers.IGuiProperties;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Only JEI discovers this class. No common registration path loads optional client APIs. */
@JeiPlugin
public final class GuabaJeiPlugin implements IModPlugin {
    private IJeiRuntime runtime;

    @Override public void onRuntimeAvailable(IJeiRuntime runtime) { this.runtime = runtime; }
    @Override public void onRuntimeUnavailable() { runtime = null; }

    @Override public ResourceLocation getPluginUid() { return ResourceLocation.fromNamespaceAndPath(ModInfo.ID, "guaba_workbench"); }
    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
            new CompressionCategory(registration.getJeiHelpers().getGuiHelper()),
            new InkJuicerCategory(registration.getJeiHelpers().getGuiHelper()),
            new NiumoTableCategory(registration.getJeiHelpers().getGuiHelper()),
            new SunavalonCategory(registration.getJeiHelpers().getGuiHelper()),
            new SunleafCategory(registration.getJeiHelpers().getGuiHelper()),
            new GuabaZaFishCategory(registration.getJeiHelpers().getGuiHelper()),
            new GuabaChargingCategory(registration.getJeiHelpers().getGuiHelper()),
            new GuabaConversionCategory(registration.getJeiHelpers().getGuiHelper()),
            new GuabaLightningCategory(registration.getJeiHelpers().getGuiHelper()));
    }
    @Override public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(InkJuicerCategory.TYPE, List.of(InkJuicerCategory.Conversion.INSTANCE));
        ItemSourceInfo.register(registration);
        registration.addRecipes(GuabaZaFishCategory.TYPE, List.of(GuabaZaFishCategory.Throw.INSTANCE));
        registration.addRecipes(GuabaLightningCategory.TYPE, List.of(GuabaLightningCategory.Conversion.INSTANCE));
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(CompressionCategory.TYPE, level.getRecipeManager().getAllRecipesFor(
            io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent.RECIPE.get()).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
        registration.addRecipes(NiumoTableCategory.TYPE, level.getRecipeManager().getAllRecipesFor(NiumoTable.RECIPE.get()).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
        registration.addRecipes(SunavalonCategory.TYPE, level.getRecipeManager().getAllRecipesFor(Sunseed.RITUAL.get()).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
        registration.addRecipes(SunleafCategory.TYPE, List.of(
            new SunleafCategory.Drop(new ItemStack(Sunseed.GUABA.leaves().get()), new ItemStack(Sunseed.SEEDS.get()), "0.5%"),
            new SunleafCategory.Drop(new ItemStack(Sunseed.MOTHER.leaves().get()), new ItemStack(Sunseed.SOUL.get()), "50%"),
            new SunleafCategory.Drop(new ItemStack(Sunseed.GUABA.leaves().get()), new ItemStack(Sunseed.GUABA.sapling().get()), "5%"),
            new SunleafCategory.Drop(new ItemStack(Sunseed.MOTHER.leaves().get()), new ItemStack(Sunseed.MOTHER.sapling().get()), "5%")));
        var recipes = level.getRecipeManager().getAllRecipesFor(WorkbenchContent.RECIPE.get()).stream()
            .sorted(Comparator.comparing(recipe -> recipe.id().toString())).map(net.minecraft.world.item.crafting.RecipeHolder::value).toList();
        registration.addRecipes(GuabaConversionCategory.TYPE, recipes);
        registration.addRecipes(GuabaChargingCategory.TYPE, level.getRecipeManager().getAllRecipesFor(ChargingContent.RECIPE.get()).stream().map(net.minecraft.world.item.crafting.RecipeHolder::value).toList());
    }
    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(io.github.vitech.pinkkicore.neoforge.juicer.InkJuicer.ITEM.get()), InkJuicerCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent.ITEM.get()), CompressionCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(NiumoTable.ITEM.get()), NiumoTableCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(Sunseed.SHRINE.get()), SunavalonCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(WorkbenchContent.ITEM.get()), GuabaConversionCategory.TYPE);
        registration.addRecipeCatalyst(new ItemStack(ChargingContent.ITEM.get()), GuabaChargingCategory.TYPE);
    }
    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiScreenHandler(GuideScreen.class, GuideGuiProperties::new);
        registration.addGlobalGuiHandler(new IGlobalGuiHandler() {
            @Override public Optional<IClickableIngredient<?>> getClickableIngredientUnderMouse(double mouseX, double mouseY) {
                if (runtime == null || !(Minecraft.getInstance().screen instanceof GuideScreen guide)) return Optional.empty();
                return guide.itemAt(mouseX, mouseY).flatMap(item -> runtime.getIngredientManager()
                        .createTypedIngredient(VanillaTypes.ITEM_STACK, item.stack())
                        .map(ingredient -> new GuideIngredient(ingredient, item.area())));
            }
        });
        registration.addRecipeClickArea(GuabaChargingScreen.class, 76, 52, 28, 20, GuabaChargingCategory.TYPE);
        registration.addGuiContainerHandler(GuabaChargingScreen.class, new IGuiContainerHandler<GuabaChargingScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(GuabaChargingScreen screen) { return screen.getExtraGuiAreas(); }
        });
        registration.addRecipeClickArea(GuabaWorkbenchScreen.class, 76, 52, 28, 20, GuabaConversionCategory.TYPE);
        registration.addGuiContainerHandler(GuabaWorkbenchScreen.class, new IGuiContainerHandler<GuabaWorkbenchScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(GuabaWorkbenchScreen screen) { return screen.getExtraGuiAreas(); }
        });
        registration.addRecipeClickArea(NiumoTableScreen.class, 76, 43, 24, 16, NiumoTableCategory.TYPE);
        registration.addGuiContainerHandler(NiumoTableScreen.class, new IGuiContainerHandler<NiumoTableScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(NiumoTableScreen screen) { return screen.getExtraGuiAreas(); }
        });
    }

    // The guide uses the whole screen, including its backdrop. Let JEI handle input without overlaying the reader.
    private record GuideGuiProperties(GuideScreen screen) implements IGuiProperties {
        @Override public Class<GuideScreen> screenClass() { return GuideScreen.class; }
        @Override public int guiLeft() { return 0; }
        @Override public int guiTop() { return 0; }
        @Override public int guiXSize() { return screenWidth(); }
        @Override public int guiYSize() { return screenHeight(); }
        @Override public int screenWidth() { return screen.width; }
        @Override public int screenHeight() { return screen.height; }
    }

    private record GuideIngredient(ITypedIngredient<ItemStack> getTypedIngredient, Rect2i getArea)
            implements IClickableIngredient<ItemStack> {}
}
