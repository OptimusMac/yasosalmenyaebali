package ru.optimus.optishop.screen;

import net.minecraft.client.Minecraft;

public class ShopGuiScreen extends ComponentableScreen {

    private final int oldScaleGui;

    public ShopGuiScreen() {
        this.mc = Minecraft.getMinecraft();
        oldScaleGui = mc.gameSettings.guiScale;
        this.mc.gameSettings.guiScale = 1;
    }

    @Override
    public void initGui() {
        super.initGui();

    }

    @Override
    public void onGuiClosed() {
        mc.gameSettings.guiScale = oldScaleGui;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        renderAll(mouseX, mouseY);
        renderHoverIfHover(mouseX, mouseY);



    }

}