package io.github.vitech.pinkkicore.forge;

import io.github.vitech.pinkkicore.forge.advancement.PinkkiTriggers;
import com.mojang.logging.LogUtils;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.galgame.GalgameBlocks;
import io.github.vitech.pinkkicore.forge.compat.galgame.TinkersGalgame;
import io.github.vitech.pinkkicore.forge.compat.galgame.TetraGalgame;
import io.github.vitech.pinkkicore.forge.compat.galgame.SilentGearGalgame;
import io.github.vitech.pinkkicore.forge.dream.GuabaBedBlock;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import io.github.vitech.pinkkicore.forge.entity.ModEntities;
import io.github.vitech.pinkkicore.forge.workbench.WorkbenchContent;
import io.github.vitech.pinkkicore.forge.effect.GuabaPotions;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import software.bernie.geckolib.GeckoLib;

/** Version-specific Forge entry point. Registers the 1.20.1 gameplay content. */
@Mod(ModInfo.ID)
public final class PinkkiCore {
    public PinkkiCore() {
        GeckoLib.initialize();
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.register(bus);
        io.github.vitech.pinkkicore.forge.karaoke.MusicBoxBlock.register(bus);
        io.github.vitech.pinkkicore.forge.zone.Zone.register(bus);
        io.github.vitech.pinkkicore.forge.structure.ReviewedStructure.register(bus);
        io.github.vitech.pinkkicore.forge.sunseed.Sunseed.register(bus);
        io.github.vitech.pinkkicore.forge.item.ZaFishLootModifier.register(bus);
        io.github.vitech.pinkkicore.forge.item.GlassShardsLootModifier.register(bus);
        io.github.vitech.pinkkicore.forge.structure.AppendLootTableModifier.register(bus);
        io.github.vitech.pinkkicore.forge.compressor.CompressorContent.register(bus);
        io.github.vitech.pinkkicore.forge.juicer.InkJuicer.register(bus);
        io.github.vitech.pinkkicore.forge.lucky.GuabaLuckyBlock.register(bus);
        ModItems.register(bus);
        io.github.vitech.pinkkicore.forge.parasol.ParasolNetwork.register();
        io.github.vitech.pinkkicore.forge.curses.WuStatue.register(bus);
        io.github.vitech.pinkkicore.forge.garrison.GarrisonContent.register(bus);
        GuabaBedBlock.register(bus);
        GalgameBlocks.register(bus);
        io.github.vitech.pinkkicore.forge.ore.PinkOreContent.register(bus);
        WorkbenchContent.register(bus);
        io.github.vitech.pinkkicore.forge.charging.ChargingContent.register(bus);
        io.github.vitech.pinkkicore.forge.niumo.NiumoTable.register(bus);
        io.github.vitech.pinkkicore.forge.compat.create.NiumoCreate.register(bus);
        io.github.vitech.pinkkicore.forge.niumo.NiumoSounds.register(bus);
        GuabaPotions.register(bus);
        if (ModList.get().isLoaded("tconstruct")) {
            TinkersGalgame.register(bus);
        }
        bus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(PinkkiTriggers::register);
        event.enqueueWork(GuabaPotions::registerBrewing);
        event.enqueueWork(io.github.vitech.pinkkicore.forge.item.NewEggItem::registerDispenser);
        event.enqueueWork(io.github.vitech.pinkkicore.forge.item.ChargedCreeperEggItem::registerDispenser);
        if (ModList.get().isLoaded("curios")) {
            event.enqueueWork(io.github.vitech.pinkkicore.forge.compat.curios.CuriosIntegration::register);
        }
        if (ModList.get().isLoaded("tetra")) {
            event.enqueueWork(TetraGalgame::register);
        }
        if (ModList.get().isLoaded("silentgear")) {
            event.enqueueWork(SilentGearGalgame::register);
        }
        LogUtils.getLogger().info(ModInfo.startupMessage());
    }
}
