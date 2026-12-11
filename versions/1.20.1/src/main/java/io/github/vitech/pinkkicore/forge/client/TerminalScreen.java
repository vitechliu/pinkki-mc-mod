package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.forge.garrison.Covenant;
import io.github.vitech.pinkkicore.forge.garrison.GarrisonContent;
import io.github.vitech.pinkkicore.forge.garrison.TerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    public TerminalScreen(TerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 200;
        imageHeight = 172;
    }

    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override protected void renderBg(GuiGraphics graphics, float delta, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xff869795);
        graphics.fill(leftPos + 1, topPos + 1, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xff172323);
        graphics.fill(leftPos + 6, topPos + 20, leftPos + imageWidth - 6, topPos + 21, 0xff62837e);
    }

    @Override protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, font.plainSubstrByWidth(title.getString(), imageWidth - 16), 8, 7, 0xffafe5d9);
        int y = 23;
        for (var covenant : Covenant.values()) {
            var item = GarrisonContent.item(covenant);
            graphics.renderItem(item.getDefaultInstance(), 8, y);
            graphics.drawString(font, item.getDescription(), 29, y + 4, 0xffeeeeee);
            String count = menu.layers(covenant) + " / " + Covenant.LIMIT;
            graphics.drawString(font, count, imageWidth - 9 - font.width(count), y + 4, 0xffafe5d9);
            y += 18;
        }
    }
}
