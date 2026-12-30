package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.core.ModInfo;
import io.github.vitech.pinkkicore.forge.curses.Curse;
import io.github.vitech.pinkkicore.forge.curses.CurseProgress;
import io.github.vitech.pinkkicore.forge.curses.WuStatue;
import io.github.vitech.pinkkicore.forge.curses.WuStatueMenu;
import io.github.vitech.pinkkicore.forge.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ModInfo.ID, value = Dist.CLIENT)
public final class WuStatueScreen extends AbstractContainerScreen<WuStatueMenu> {
    private static final int ROSE = 0xffffb5cd, JADE = 0xff90f1ca, TEXT = 0xfff7eee8;
    private final Button[] tabs = new Button[Curse.values().length];
    private Curse selected = Curse.MALICE;
    private Button submit, night;

    static void register() {
        MenuScreens.register(WuStatue.MENU.get(), WuStatueScreen::new);
        CurseProgress.onClientSync(flags -> {
            var player = Minecraft.getInstance().player;
            if (player != null) CurseProgress.set(player, flags);
        });
    }

    private WuStatueScreen(WuStatueMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 304;
        imageHeight = 206;
    }

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable("gui.pinkkicore.wu." + key, args);
    }
    private static MutableComponent progress(int flags) {
        return text("progress", Integer.bitCount(flags & Curse.ALL));
    }

    @SubscribeEvent public static void tooltip(ItemTooltipEvent event) {
        if (!event.getItemStack().is(ModItems.WU_RING.get()) || event.getEntity() == null) return;
        int flags = CurseProgress.flags(event.getEntity());
        var lines = event.getToolTip();
        lines.add(progress(flags).withStyle(ChatFormatting.GOLD));
        boolean detailed = Screen.hasShiftDown();
        for (var curse : Curse.values()) {
            boolean done = curse.lifted(flags);
            var line = text(done ? "done" : "pending", curse.title()).withStyle(done ? ChatFormatting.GREEN : ChatFormatting.LIGHT_PURPLE);
            if (detailed && !done) line.append("  ").append(text("payment", curse.material().getDescription(), Curse.COST)
                .withStyle(ChatFormatting.YELLOW));
            lines.add(line);
            if (detailed) {
                lines.add(text("penalty", curse.penalty()).withStyle(ChatFormatting.GRAY));
                lines.add(text("reward", curse.reward()).withStyle(done ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            }
        }
        if (Curse.TERROR.lifted(flags)) lines.add(text(CurseProgress.nightEnabled(flags) ? "on" : "off"));
        if (!detailed) lines.add(text("shift").withStyle(ChatFormatting.GRAY));
    }

    @Override protected void init() {
        super.init();
        for (var curse : Curse.values()) {
            tabs[curse.ordinal()] = addRenderableWidget(Button.builder(curse.title(), b -> selected = curse)
                .bounds(leftPos + 10, topPos + 31 + curse.ordinal() * 27, 80, 22).build());
        }
        night = addRenderableWidget(Button.builder(Component.empty(), b -> send(CurseProgress.nightEnabled(menu.flags())
            ? WuStatueMenu.DISABLE_NIGHT : WuStatueMenu.ENABLE_NIGHT))
            .bounds(leftPos + 10, topPos + 174, 96, 22).build());
        submit = addRenderableWidget(Button.builder(Component.empty(), b -> send(selected.ordinal()))
            .bounds(leftPos + 113, topPos + 174, 181, 22).build());
        updateButtons();
    }

    private void send(int button) {
        if (minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
    }

    private void updateButtons() {
        int flags = menu.flags();
        for (var curse : Curse.values()) {
            var tab = tabs[curse.ordinal()];
            tab.setMessage(Component.literal(curse == selected ? "> " : "").append(curse.title())
                .append(curse.lifted(flags) ? " ✓" : "").withStyle(curse.lifted(flags) ? ChatFormatting.GREEN : ChatFormatting.WHITE));
        }
        night.active = menu.wearing() && Curse.TERROR.lifted(flags);
        night.setMessage(text(!Curse.TERROR.lifted(flags) ? "locked" : CurseProgress.nightEnabled(flags) ? "on" : "off"));
        boolean done = selected.lifted(flags);
        submit.active = menu.wearing() && !done && menu.count(selected) >= Curse.COST;
        submit.setMessage(text(!menu.wearing() ? "wear" : done ? "lifted" : submit.active ? "submit" : "short"));
    }

    @Override public void render(GuiGraphics g, int x, int y, float delta) {
        updateButtons();
        renderBackground(g);
        super.render(g, x, y, delta);
    }

    @Override protected void renderBg(GuiGraphics g, float delta, int x, int y) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xffbe8394);
        g.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff241c2a);
        g.fill(leftPos + 8, topPos + 24, leftPos + 296, topPos + 25, 0xff75495a);
        g.fill(leftPos + 97, topPos + 30, leftPos + 295, topPos + 166, 0xff392939);
    }

    @Override protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 11, 9, ROSE);
        var progress = progress(menu.flags());
        g.drawString(font, progress, 293 - font.width(progress), 9, JADE);
        g.drawWordWrap(font, text("penalty", selected.penalty()), 104, 38, 184, ROSE);
        g.drawWordWrap(font, text("reward", selected.reward()), 104, 85, 184, JADE);
        var item = selected.material();
        g.renderItem(item.getDefaultInstance(), 104, 141);
        g.drawString(font, text("payment", item.getDescription(), Curse.COST), 125, 138, TEXT);
        g.drawString(font, text("held", menu.count(selected)), 125, 151, menu.count(selected) >= Curse.COST ? JADE : ROSE);
    }
}
