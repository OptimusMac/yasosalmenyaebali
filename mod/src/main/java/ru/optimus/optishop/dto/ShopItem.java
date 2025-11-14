package ru.optimus.optishop.dto;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class ShopItem {
    public ItemStack itemStack;
    public String name;
    public int price;
    public int x, y;

    public ShopItem(ItemStack itemStack, String name, int price) {
        this.itemStack = itemStack;
        this.name = name;
        this.price = price;
    }

    public void render(Minecraft mc, int x, int y, int mouseX, int mouseY, FontRenderer fontRenderer, float zLevel) {
        this.x = x;
        this.y = y;

        boolean isHovered = isMouseOver(mouseX, mouseY);

        // Стильная карточка предмета
        drawItemCard(x, y, isHovered);

        // Иконка предмета
        renderItemIcon(mc, x, y, zLevel, fontRenderer);

        // Цена
        renderPrice(fontRenderer, x, y);

        // Эффект при наведении
        if (isHovered) {
            drawHoverEffect(x, y);
        }
    }

    private void drawItemCard(int x, int y, boolean isHovered) {
        int bgColor = isHovered ? 0x664A90E2 : 0x66454545;
        int borderColor = isHovered ? 0xAAFFFFFF : 0x66FFFFFF;

        // Фон
        Gui.drawRect(x - 3, y - 3, x + 19, y + 19, bgColor);

        // Рамка
        Gui.drawRect(x - 3, y - 3, x + 19, y - 2, borderColor);
        Gui.drawRect(x - 3, y + 18, x + 19, y + 19, borderColor);
        Gui.drawRect(x - 3, y - 3, x - 2, y + 19, borderColor);
        Gui.drawRect(x + 18, y - 3, x + 19, y + 19, borderColor);
    }

    private void renderItemIcon(Minecraft mc, int x, int y, float zLevel, FontRenderer fontRenderer) {
        GL11.glPushMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        RenderHelper.enableGUIStandardItemLighting();
        RenderItem.getInstance().renderItemAndEffectIntoGUI(fontRenderer, mc.getTextureManager(), itemStack, x, y);
        RenderItem.getInstance().renderItemOverlayIntoGUI(fontRenderer, mc.getTextureManager(), itemStack, x, y);
        RenderHelper.disableStandardItemLighting();

        GL11.glPopMatrix();
    }

    private void renderPrice(FontRenderer fontRenderer, int x, int y) {
        String priceText = String.valueOf(price);
        int priceWidth = fontRenderer.getStringWidth(priceText);
        int priceX = x + 8 - priceWidth / 2;
        int priceY = y + 20;

        // Фон цены
        Gui.drawRect(priceX - 2, priceY, priceX + priceWidth + 2, priceY + 10, 0xDD000000);
        // Текст цены
        fontRenderer.drawStringWithShadow(priceText, priceX, priceY + 1, 0xFF00FF7F);
    }

    private void drawHoverEffect(int x, int y) {
        Gui.drawRect(x - 3, y - 3, x + 19, y + 19, 0x3300A8FF);
    }

    public boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= x - 3 && mouseX <= x + 19 && mouseY >= y - 3 && mouseY <= y + 32;
    }
}