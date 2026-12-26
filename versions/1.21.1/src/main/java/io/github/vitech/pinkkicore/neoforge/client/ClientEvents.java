package io.github.vitech.pinkkicore.neoforge.client;

import net.neoforged.fml.common.EventBusSubscriber;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import io.github.vitech.pinkkicore.neoforge.workbench.WorkbenchContent;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

@EventBusSubscriber(modid = ModInfo.ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}
    @SubscribeEvent public static void onSoundLoad(net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent event) {
        SilenceFieldAudio.onEngineLoad(event.getEngine());
    }
    @SubscribeEvent public static void registerKeys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) {
        event.register(TerminalKey.OPEN);
    }
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(ModItems.GUABA_BOW.get(), ResourceLocation.parse("pull"), (stack, level, entity, seed) ->
                entity == null || entity.getUseItem() != stack ? 0F : (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20F);
            ItemProperties.register(ModItems.GUABA_BOW.get(), ResourceLocation.parse("pulling"), (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1F : 0F);
        });
    }
    @SubscribeEvent public static void menus(net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) {
            event.register(io.github.vitech.pinkkicore.neoforge.garrison.GarrisonContent.MENU.get(), TerminalScreen::new);
            event.register(io.github.vitech.pinkkicore.neoforge.niumo.NiumoTable.MENU.get(), NiumoTableScreen::new);
            event.register(io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent.MENU.get(), CompressorScreen::new);
            event.register(WorkbenchContent.MENU.get(), GuabaWorkbenchScreen::new);
            event.register(io.github.vitech.pinkkicore.neoforge.charging.ChargingContent.MENU.get(), GuabaChargingScreen::new);
    }
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.LITTLE_WHITE_RAT.get(), ctx -> new WhiteSeriesRenderer<>(ctx, "little_white_rat"));
        event.registerEntityRenderer(ModEntities.WHITE_SAINT_EMPEROR.get(), ctx -> new WhiteSeriesRenderer<>(ctx, "white_saint_emperor"));
        event.registerEntityRenderer(ModEntities.WHITE_CANNONBALL.get(), ctx -> new net.minecraft.client.renderer.entity.ThrownItemRenderer<>(ctx, 1.75F, true));
        event.registerEntityRenderer(ModEntities.HAMMER_SNAKE.get(), ctx -> new GeoEntityRenderer<>(ctx,
            new DefaultedEntityGeoModel<>(ModEntities.HAMMER_SNAKE.getId())));
        event.registerEntityRenderer(ModEntities.INK_PASTA.get(), ctx -> new HumanoidNpcRenderer<>(ctx, "ink_pasta"));
        event.registerEntityRenderer(ModEntities.GUABA_YINGRONG.get(), GuabaYingrongRenderer::new);
        event.registerEntityRenderer(ModEntities.YUE_TIAN_HAN.get(), YueTianHanRenderer::new);
        event.registerEntityRenderer(ModEntities.JIAOCHOU_CAT.get(), JiaochouCatRenderer::new);
        event.registerEntityRenderer(ModEntities.SILENCE_MO_GAN.get(), ctx -> new HumanoidNpcRenderer<>(ctx, "silence_mo_gan"));
        event.registerEntityRenderer(ModEntities.PINKKI.get(), PinkkiRenderer::new);
        event.registerEntityRenderer(ModEntities.BULLMAN.get(), ctx -> new NiumoMobRenderer(ctx, "bullman"));
        event.registerEntityRenderer(ModEntities.LAO_CAI.get(), ctx -> new NiumoMobRenderer(ctx, "lao_cai"));
        event.registerEntityRenderer(ModEntities.LITTLE_ZHANG.get(), ZhangRenderer::new);
        event.registerEntityRenderer(ModEntities.BIG_ZHANG.get(), ZhangRenderer::new);
        event.registerEntityRenderer(ModEntities.GLASS_SHARD.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.NEW_EGG.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.MALISS_TB_11.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.GUABA_ZA_FISH.get(), net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.BINGWA.get(), BingwaRenderer::new);
        event.registerEntityRenderer(ModEntities.GUABA_DRAGON.get(), GuabaDragonRenderer::new);
        event.registerEntityRenderer(ModEntities.PET_GUABA_DRAGON.get(), GuabaDragonRenderer::new);
    }
}
