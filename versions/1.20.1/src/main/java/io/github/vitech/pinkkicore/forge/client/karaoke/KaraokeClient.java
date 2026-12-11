package io.github.vitech.pinkkicore.forge.client.karaoke;

import com.mojang.logging.LogUtils;
import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.karaoke.MusicBoxPlayback;
import java.io.IOException;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class KaraokeClient {
    private record Assets(LyricTimeline lyrics, SongAudio audio) {}
    private static final Assets EMPTY = new Assets(new LyricTimeline(List.of()), null);
    private static Assets assets = EMPTY;
    private static MusicBoxPlayback.Song selected;
    private static MusicBoxSound sound;

    @Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Resources {
        @SubscribeEvent
        public static void register(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener(new SimplePreparableReloadListener<Assets>() {
                @Override
                protected Assets prepare(ResourceManager manager, ProfilerFiller profiler) {
                    var lyrics = new ResourceLocation(ModInfo.ID, "karaoke/huapai.json");
                    var music = new ResourceLocation(ModInfo.ID, "sounds/zone/huapai.ogg");
                    try (var reader = manager.openAsReader(lyrics); var input = manager.open(music)) {
                        return new Assets(LyricTimeline.read(reader), SongAudio.decode(input));
                    } catch (IOException | RuntimeException e) {
                        LogUtils.getLogger().error("Failed to load music box audio or lyrics", e);
                        return EMPTY;
                    }
                }

                @Override
                protected void apply(Assets loaded, ResourceManager manager, ProfilerFiller profiler) {
                    stop(Minecraft.getInstance());
                    assets = loaded;
                }
            });
        }
    }

    private static void stop(Minecraft mc) {
        if (sound != null) {
            sound.cancel();
            mc.getSoundManager().stop(sound);
            sound = null;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        long now = Util.getMillis();
        var nearest = mc.level == null || mc.player == null || mc.isPaused() ? null
            : MusicBoxPlayback.of(mc.level).nearest(mc.player.position(), MusicBoxPlayback.AUDIBLE_RADIUS, selected, now);
        if (nearest != selected) {
            stop(mc);
            selected = nearest;
        }
        if (selected == null || assets.audio == null) return;
        if (mc.options.getSoundSourceVolume(SoundSource.RECORDS) <= 0
                || mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0) {
            stop(mc);
        } else if (sound == null) {
            sound = new MusicBoxSound(selected, assets.audio);
            mc.getSoundManager().play(sound);
        }
    }

    @SubscribeEvent
    public static void lyrics(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (selected == null || mc.player == null || mc.options.hideGui) return;
        double distance = mc.player.getPosition(event.getPartialTick()).distanceTo(selected.pos().getCenter());
        int alpha = LyricTimeline.opacity(distance);
        if (alpha < 4) return; // Vanilla font treats alpha values below 4 as opaque.
        long ms = selected.elapsed(Util.getMillis());
        var line = assets.lyrics.at(ms);
        if (line == null) return;
        var graphics = event.getGuiGraphics();
        int x = (graphics.guiWidth() - mc.font.width(line.text())) / 2;
        int y = graphics.guiHeight() - 66;
        int width = (int) Math.round(line.blueWidth(ms, mc.font::width));
        if (width < mc.font.width(line.text())) {
            graphics.enableScissor(x + width, y, graphics.guiWidth(), y + mc.font.lineHeight + 1);
            graphics.drawString(mc.font, line.text(), x, y, (alpha << 24) | 0xffffff);
            graphics.disableScissor();
        }
        if (width > 0) {
            graphics.enableScissor(x, y, x + width, y + mc.font.lineHeight + 1);
            graphics.drawString(mc.font, line.text(), x, y, (alpha << 24) | 0x419cff);
            graphics.disableScissor();
        }
    }
}
