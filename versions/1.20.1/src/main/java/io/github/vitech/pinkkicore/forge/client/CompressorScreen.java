package io.github.vitech.pinkkicore.forge.client;

import io.github.vitech.pinkkicore.forge.compressor.CompressionRecipe;
import io.github.vitech.pinkkicore.forge.compressor.CompressorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public final class CompressorScreen extends AbstractContainerScreen<CompressorMenu> {
    private Button refund;

    public CompressorScreen(CompressorMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 177;
        inventoryLabelY = 83;
    }
    @Override protected void init() {
        super.init();
        refund = addRenderableWidget(Button.builder(Component.translatable("gui.pinkkicore.compressor.refund"),
            button -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
            .bounds(leftPos + 107, topPos + 59, 59, 18).build());
    }
    @Override protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xff655040);
        g.fill(x+2, y+2, x+174, y+175, 0xffdfcab0);
        for (var slot : menu.slots) {
            g.fill(x+slot.x-1, y+slot.y-1, x+slot.x+17, y+slot.y+17, 0xff765b49);
            g.fill(x+slot.x, y+slot.y, x+slot.x+16, y+slot.y+16, 0xffbca791);
        }
        g.drawString(font, Component.translatable("gui.pinkkicore.input"), x+10, y+23, 0x503b2f, false);
        g.drawString(font, Component.translatable("gui.pinkkicore.output"), x+134, y+23, 0x503b2f, false);
        g.renderItem(menu.material(), x+44, y+34);
        g.drawCenteredString(font, menu.count()+" / "+CompressionRecipe.BATCH_SIZE, x+96, y+38, 0xffffff);
        g.fill(x+43, y+52, x+133, y+56, 0xff705343);
        g.fill(x+43, y+52, x+43+90*menu.count()/CompressionRecipe.BATCH_SIZE, y+56, 0xffba4432);
        if (menu.count() == CompressionRecipe.BATCH_SIZE) {
            g.drawString(font, Component.translatable("gui.pinkkicore.compressor.collect"), x+10, y+65, 0x88291e, false);
        }
    }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        refund.active = menu.count() > 0 || menu.getSlot(0).hasItem();
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
