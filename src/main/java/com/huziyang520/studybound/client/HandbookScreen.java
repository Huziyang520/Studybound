package com.huziyang520.studybound.client;

import com.huziyang520.studybound.Constants;
import com.huziyang520.studybound.menu.HandbookLayout;
import com.huziyang520.studybound.menu.HandbookMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Vanilla chest-style screen: a light beveled panel, the solar board texture on top and the normal
 * player inventory below. Slot items and the hover highlight are drawn by the vanilla container
 * screen; the page itself is a single static texture.
 */
public class HandbookScreen extends AbstractContainerScreen<HandbookMenu> {

    private static final Identifier BACKGROUND =
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/gui/handbook.png");

    public HandbookScreen(HandbookMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, HandbookLayout.IMAGE_WIDTH, HandbookLayout.IMAGE_HEIGHT);
        this.titleLabelX = 10;
        this.titleLabelY = 7;
        this.inventoryLabelX = HandbookLayout.PLAYER_X;
        this.inventoryLabelY = 158;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0,
                imageWidth, imageHeight, HandbookLayout.IMAGE_WIDTH, HandbookLayout.IMAGE_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        Component count = Component.translatable("gui.studybound.handbook.count",
                menu.unlockedCount(), HandbookMenu.BOARD_SLOTS);
        int x = leftPos + imageWidth - 10 - font.width(count);
        graphics.text(font, count, x, topPos + 8, 0x404040, false);
    }
}
