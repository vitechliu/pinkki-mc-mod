package io.github.vitech.pinkkicore.neoforge;

import io.github.vitech.pinkkicore.neoforge.advancement.PinkkiTriggers;
import com.mojang.logging.LogUtils;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.neoforge.galgame.GalgameBlocks;
import io.github.vitech.pinkkicore.neoforge.compat.galgame.SilentGearGalgame;
import io.github.vitech.pinkkicore.neoforge.dream.GuabaBedBlock;
import io.github.vitech.pinkkicore.neoforge.item.ModItems;
import io.github.vitech.pinkkicore.neoforge.entity.ModEntities;
import io.github.vitech.pinkkicore.neoforge.workbench.WorkbenchContent;
import io.github.vitech.pinkkicore.neoforge.effect.GuabaPotions;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Version-specific Forge entry point. Registers the 1.20.1 gameplay content. */
@Mod(ModInfo.ID)
public final class PinkkiCore {
    public PinkkiCore(net.neoforged.bus.api.IEventBus bus) {
        PinkkiTriggers.register(bus);
        ModEntities.register(bus);
        io.github.vitech.pinkkicore.neoforge.karaoke.MusicBoxBlock.register(bus);
        io.github.vitech.pinkkicore.neoforge.zone.Zone.register(bus);
        io.github.vitech.pinkkicore.neoforge.structure.ReviewedStructure.register(bus);
        io.github.vitech.pinkkicore.neoforge.sunseed.Sunseed.register(bus);
        io.github.vitech.pinkkicore.neoforge.item.ZaFishLootModifier.register(bus);
        io.github.vitech.pinkkicore.neoforge.item.GlassShardsLootModifier.register(bus);
        io.github.vitech.pinkkicore.neoforge.structure.AppendLootTableModifier.register(bus);
        io.github.vitech.pinkkicore.neoforge.compressor.CompressorContent.register(bus);
        io.github.vitech.pinkkicore.neoforge.juicer.InkJuicer.register(bus);
        io.github.vitech.pinkkicore.neoforge.lucky.GuabaLuckyBlock.register(bus);
        ModItems.register(bus);
        io.github.vitech.pinkkicore.neoforge.garrison.GarrisonContent.register(bus);
        GuabaBedBlock.register(bus);
        GalgameBlocks.register(bus);
        io.github.vitech.pinkkicore.neoforge.ore.PinkOreContent.register(bus);
        WorkbenchContent.register(bus);
        io.github.vitech.pinkkicore.neoforge.charging.ChargingContent.register(bus);
        io.github.vitech.pinkkicore.neoforge.niumo.NiumoTable.register(bus);
        io.github.vitech.pinkkicore.neoforge.niumo.NiumoSounds.register(bus);
        GuabaPotions.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(GuabaPotions::registerBrewing);
        bus.addListener(io.github.vitech.pinkkicore.neoforge.workbench.MachineCapabilities::register);
        bus.addListener(this::onCommonSetup);
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {

        event.enqueueWork(io.github.vitech.pinkkicore.neoforge.item.NewEggItem::registerDispenser);
        event.enqueueWork(io.github.vitech.pinkkicore.neoforge.item.ChargedCreeperEggItem::registerDispenser);
        if (ModList.get().isLoaded("curios")) {
            event.enqueueWork(io.github.vitech.pinkkicore.neoforge.compat.curios.CuriosIntegration::register);
        }
        if (ModList.get().isLoaded("silentgear")) {
            event.enqueueWork(SilentGearGalgame::register);
        }
        LogUtils.getLogger().info(ModInfo.startupMessage());
    }
}
