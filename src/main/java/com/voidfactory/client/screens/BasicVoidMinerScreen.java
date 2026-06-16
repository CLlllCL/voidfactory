package com.voidfactory.client.screens;

import com.voidfactory.menus.BasicVoidMinerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * 基础虚空矿井的 GUI 界面。
 *
 * <p>风格复用原版容器：灰色面板 + 右侧 27 槽储物区 + 左侧开始/停止按钮。</p>
 */
public class BasicVoidMinerScreen extends AbstractContainerScreen<BasicVoidMinerMenu> {

    /** 原版空槽位精灵图，用于在自定义背景上绘制槽位底框。 */
    private static final ResourceLocation SLOT_SPRITE = ResourceLocation.withDefaultNamespace("container/slot");

    private Button toggleButton;

    public BasicVoidMinerScreen(BasicVoidMinerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 230;
        this.imageHeight = 214;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 17;
        this.inventoryLabelY = 104;
    }

    @Override
    protected void init() {
        super.init();
        // 按钮缩小并左移，避免与右侧机器储物空间重叠
        this.toggleButton = Button.builder(getButtonText(), btn -> {
                    if (this.minecraft != null && this.minecraft.gameMode != null) {
                        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 0);
                    }
                })
                .bounds(this.leftPos + 8, this.topPos + 20, 44, 18)
                .build();
        this.addRenderableWidget(this.toggleButton);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // 原版风格主面板（浅灰底）
        guiGraphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xFFC6C6C6);
        // 上/左边框（深）
        guiGraphics.fill(x, y, x + this.imageWidth, y + 1, 0xFF373737);
        guiGraphics.fill(x, y, x + 1, y + this.imageHeight, 0xFF373737);
        // 下/右边框（亮）
        guiGraphics.fill(x + this.imageWidth - 1, y, x + this.imageWidth, y + this.imageHeight, 0xFFFFFFFF);
        guiGraphics.fill(x, y + this.imageHeight - 1, x + this.imageWidth, y + this.imageHeight, 0xFFFFFFFF);

        // 绘制所有槽位背景（原版 1.21 的 AbstractContainerScreen 不再自动绘制槽位底框）
        for (Slot slot : this.menu.slots) {
            guiGraphics.blitSprite(SLOT_SPRITE, x + slot.x, y + slot.y, 16, 16);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.toggleButton.setMessage(getButtonText());
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private Component getButtonText() {
        return Component.translatable(this.menu.isRunning() ? "button.voidfactory.stop" : "button.voidfactory.start");
    }
}
