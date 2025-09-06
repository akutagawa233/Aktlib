package com.akutagawa.aktlib.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TwoStateImageButton extends Button {
    protected final ResourceLocation resourceLocation;
    protected final int xTexStart;
    protected final int yTexStart;
    protected final int xTexPress;
    protected final int yTexPress;
    protected final int textureWidth;
    protected final int textureHeight;
    private boolean isActive;

    public TwoStateImageButton(int x, int y, int width, int height,
                               int xTexStart, int yTexStart, int xDiffTex, int yDiffTex,
                               ResourceLocation resourceLocation,
                               int textureWidth, int textureHeight,
                               OnPress onPress, Component message) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.xTexStart = xTexStart;
        this.yTexStart = yTexStart;
        this.xTexPress = xDiffTex;
        this.yTexPress = yDiffTex;
        this.resourceLocation = resourceLocation;
        this.isActive = false; // 初始状态
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();

        // 设置纹理
        RenderSystem.setShaderTexture(0, this.resourceLocation);

        // 计算纹理的垂直偏移：按下时使用按下按钮的偏移量，否则使用原始位置
        int uOffset = this.xTexStart;
        int vOffset = this.yTexStart;

        if (this.isActive) {
            uOffset = this.xTexPress;
            vOffset = this.yTexPress;
        }

        // 渲染按钮纹理
        guiGraphics.blit(this.resourceLocation,
                this.getX(), this.getY(),
                uOffset, vOffset,
                this.width, this.height,
                this.textureWidth, this.textureHeight);

        // 渲染按钮文本
        guiGraphics.drawCenteredString(minecraft.font,
                this.getMessage(),
                this.getX() + this.width / 2,
                this.getY() + (this.height - 8) / 2,
                0xFFFFFF);
    }

    @Override
    public void onPress() {
        this.isActive = !this.isActive; // 切换状态
        super.onPress();
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

}