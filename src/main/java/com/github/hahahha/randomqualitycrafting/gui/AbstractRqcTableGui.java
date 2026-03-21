package com.github.hahahha.randomqualitycrafting.gui;

import net.minecraft.Container;
import net.minecraft.GuiContainer;
import net.minecraft.ResourceLocation;
import net.minecraft.StatCollector;
import org.lwjgl.opengl.GL11;

public abstract class AbstractRqcTableGui extends GuiContainer {
    private final String titleKey;
    private final ResourceLocation texture;

    protected AbstractRqcTableGui(Container container, String titleKey, String texturePath) {
        super(container);
        this.titleKey = titleKey;
        this.texture = new ResourceLocation("randomqualitycrafting", texturePath);
        this.xSize = 176;
        this.ySize = 166;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        String title = StatCollector.translateToLocal(this.titleKey);
        this.fontRenderer.drawString(title, (this.xSize - this.fontRenderer.getStringWidth(title)) / 2, 6, 4210752);
        this.fontRenderer.drawString(StatCollector.translateToLocal("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTick, int mouseX, int mouseY) {
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        this.mc.getTextureManager().bindTexture(this.texture);
        int x = (this.width - this.xSize) / 2;
        int y = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(x, y, 0, 0, this.xSize, this.ySize);
    }
}
