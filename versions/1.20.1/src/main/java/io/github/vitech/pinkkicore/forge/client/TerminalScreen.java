package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.forge.garrison.Covenant;
import io.github.vitech.pinkkicore.forge.garrison.GarrisonContent;
import io.github.vitech.pinkkicore.forge.garrison.TerminalMenu;
import java.math.BigDecimal;
import java.math.RoundingMode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

public final class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private static final Covenant[] ALL = Covenant.values();
    private static final int ROWS = 8, ROW = 20, TOP = 26, TRACK = ROWS * ROW;
    private static final int LAST = ALL.length - ROWS, THUMB = TRACK * ROWS / ALL.length;
    private static final int MINT = 0xffafe5d9, WHITE = 0xffeeeeee;
    private int first;
    private int grab = -1;
    private Covenant selected = ALL[0];
    private Button toggle;

    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 306;
        imageHeight = 194;
    }

    private static Component label(String key, Object... args) {
        return Component.translatable("gui.pinkkicore.terminal." + key, args);
    }

    @Override protected void init() {
        super.init();
        toggle = addRenderableWidget(Button.builder(Component.empty(), button -> {
            int action = selected.ordinal() * 2 + (menu.active(selected) ? 0 : 1);
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, action);
        }).bounds(leftPos + 153, topPos + 163, 142, 20).build());
    }

    private boolean full() {
        return !selected.passive && !menu.active(selected) && menu.layers(selected) > 0 && menu.used() >= menu.capacity();
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        toggle.active = !selected.passive && menu.layers(selected) > 0 && !full();
        toggle.setMessage(label(menu.layers(selected) == 0 ? "missing" : selected.passive ? "passive"
            : menu.active(selected) ? "disable" : "enable"));
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override protected void renderBg(GuiGraphics g, float delta, int mx, int my) {
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff869795);
        g.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff172323);
        g.fill(leftPos + 6, topPos + 20, leftPos + imageWidth - 6, topPos + 21, 0xff62837e);
    }

    private static Component name(Covenant c) { return GarrisonContent.item(c).getDescription(); }

    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        var slots = label("slots", menu.used(), menu.capacity());
        g.drawString(font, font.plainSubstrByWidth(title.getString(), imageWidth - 24 - font.width(slots)), 8, 7, MINT);
        g.drawString(font, slots, imageWidth - 9 - font.width(slots), 7, MINT);
        g.fill(136, TOP, 142, TOP + TRACK, 0xff0e1919);
        int thumbY = TOP + first * (TRACK - THUMB) / LAST;
        g.fill(136, thumbY, 142, thumbY + THUMB, MINT);
        for (int i = 0; i < ROWS; i++) {
            var c = ALL[first + i];
            int y = TOP + i * ROW;
            boolean hover = isHovering(7, y, 126, ROW - 1, mx, my);
            if (c == selected || hover) g.fill(6, y, 134, y + ROW - 1, c == selected ? 0xffffd384 : MINT);
            g.fill(7, y + 1, 133, y + ROW - 2, menu.active(c) ? 0xff205a40 : 0xff253534);
            g.renderItem(GarrisonContent.item(c).getDefaultInstance(), 9, y + 1);
            g.drawString(font, font.plainSubstrByWidth(name(c).getString(), 80), 27, y + 5,
                menu.layers(c) == 0 ? 0xff899594 : WHITE);
            String count = Integer.toString(menu.layers(c));
            g.drawString(font, count, 130 - font.width(count), y + 5, MINT);
        }
        int n = menu.layers(selected);
        g.renderItem(GarrisonContent.item(selected).getDefaultInstance(), 153, 27);
        g.drawString(font, name(selected), 173, 31, MINT);
        g.drawString(font, n + " / " + selected.limit, 154, 51, WHITE);
        var state = label(selected.passive ? "passive" : menu.active(selected) ? "on" : "off");
        g.drawString(font, state, 295 - font.width(state), 51, menu.active(selected) ? 0xff85edaa : MINT);
        g.fill(153, 66, 295, 67, 0xff466663);
        g.drawWordWrap(font, description(n), 154, 74, 141, WHITE);
        if (full()) g.drawWordWrap(font, label("full"), 154, 138, 141, 0xffffcf82);
    }

    private static String number(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private Component description(int n) {
        int mastery = menu.layers(Covenant.MASTERY);
        String value = switch (selected) {
            case PRECISION, ASSAULT, SWIFTNESS, DEXTERITY -> number(Covenant.boost(n, mastery) * 100);
            case SUPPORT -> number(n / 30.0);
            case FORTITUDE -> Integer.toString(Covenant.health(n));
            case MASTERY -> Integer.toString(n * 10);
            case INVESTOR -> Integer.toString(Math.min(100, n));
            default -> number(n / 10.0);
        };
        return label(selected.id, value, number(selected == Covenant.INVESTOR && n < 100 ? 0 : n / 10.0), mastery * 10);
    }

    @Override public boolean mouseScrolled(double x, double y, double delta) {
        if (!isHovering(6, TOP, 137, TRACK, x, y)) return super.mouseScrolled(x, y, delta);
        first = Mth.clamp(first - (int)Math.signum(delta), 0, LAST);
        return true;
    }

    private void scroll(double y) {
        first = Mth.clamp((int)Math.round((y - topPos - TOP - grab) * LAST / (TRACK - THUMB)), 0, LAST);
    }

    @Override public boolean mouseClicked(double x, double y, int button) {
        int offset = (int)(y - topPos - TOP);
        if (button == 0 && isHovering(136, TOP, 6, TRACK, x, y)) {
            int local = offset - first * (TRACK - THUMB) / LAST;
            grab = local >= 0 && local < THUMB ? local : THUMB / 2;
            scroll(y);
            return true;
        }
        if (button == 0 && isHovering(6, TOP, 128, TRACK, x, y)) {
            selected = ALL[first + Mth.clamp(offset / ROW, 0, ROWS - 1)];
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (grab < 0) return super.mouseDragged(x, y, button, dx, dy);
        scroll(y);
        return true;
    }

    @Override public boolean mouseReleased(double x, double y, int button) {
        grab = -1;
        return super.mouseReleased(x, y, button);
    }
}
