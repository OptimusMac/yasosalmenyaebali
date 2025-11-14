package ru.optimus.optishop.dto;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;

import static net.minecraft.client.gui.Gui.drawRect;

public class ShopButton {
    public int id;
    public int x, y, width, height;
    public String displayText;
    public String icon;
    public int baseColor;
    public boolean isModern;

    public ShopButton(int id, int x, int y, int width, int height, String displayText, int baseColor, boolean isModern) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.displayText = displayText;
        this.baseColor = baseColor;
        this.isModern = isModern;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY, FontRenderer fontRenderer) {
        boolean isHovered = isMouseOver(mouseX, mouseY);

        if (isModern) {
            drawModernButton(mc, mouseX, mouseY, fontRenderer, isHovered);
        } else {
            drawClassicButton(mc, mouseX, mouseY, fontRenderer, isHovered);
        }
    }

    private void drawModernButton(Minecraft mc, int mouseX, int mouseY, FontRenderer fontRenderer, boolean isHovered) {
        // Анимированный цвет с плавным переходом
        int color = isHovered ? lightenColor(baseColor, 40) : baseColor;
        int textColor = isHovered ? 0xFFFFFF : 0xF0F0F0;
        int borderColor = isHovered ? 0x66FFFFFF : 0x33FFFFFF;

        // Основной фон кнопки
        drawRect(x, y, x + width, y + height, color);

        // Стильная рамка
        drawRect(x, y, x + width, y + 1, borderColor); // Верх
        drawRect(x, y + height - 1, x + width, y + height, borderColor); // Низ
        drawRect(x, y, x + 1, y + height, borderColor); // Лево
        drawRect(x + width - 1, y, x + width, y + height, borderColor); // Право

        // Акцентная полоса слева для выбранных кнопок
        if (isHovered) {
            drawRect(x, y, x + 3, y + height, 0xAAFFFFFF);
        }

        // Рендер иконки и текста
        renderButtonContent(fontRenderer, textColor);

        // Эффект подсветки при наведении
        if (isHovered) {
            drawRect(x, y, x + width, y + height, 0x20FFFFFF);
        }
    }

    private void drawClassicButton(Minecraft mc, int mouseX, int mouseY, FontRenderer fontRenderer, boolean isHovered) {
        int color = isHovered ? lightenColor(baseColor, 20) : baseColor;
        int textColor = isHovered ? 0xFFFFFF : 0xE0E0E0;

        // Классический прямоугольник
        drawRect(x, y, x + width, y + height, color);

        // Простая рамка
        drawRect(x, y, x + width, y + 1, 0xFF555555);
        drawRect(x, y + height - 1, x + width, y + height, 0xFF555555);
        drawRect(x, y, x + 1, y + height, 0xFF555555);
        drawRect(x + width - 1, y, x + width, y + height, 0xFF555555);

        // Центрированный текст
        int textWidth = fontRenderer.getStringWidth(displayText);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - 8) / 2;
        fontRenderer.drawStringWithShadow(displayText, textX, textY, textColor);
    }

    private void renderButtonContent(FontRenderer fontRenderer, int textColor) {
        if (icon != null && !icon.isEmpty()) {
            // Рендер с иконкой слева
            fontRenderer.drawStringWithShadow(icon, x + 10, y + (height - 8) / 2, textColor);

            // Текст после иконки
            int textX = x + 30;
            int availableWidth = width - 40; // Отступы слева и справа
            String displayText = getEllipsisText(fontRenderer, this.displayText, availableWidth);
            fontRenderer.drawStringWithShadow(displayText, textX, y + (height - 8) / 2, textColor);
        } else {
            // Центрированный текст без иконки
            int availableWidth = width - 20;
            String displayText = getEllipsisText(fontRenderer, this.displayText, availableWidth);
            int textWidth = fontRenderer.getStringWidth(displayText);
            int textX = x + (width - textWidth) / 2;
            int textY = y + (height - 8) / 2;
            fontRenderer.drawStringWithShadow(displayText, textX, textY, textColor);
        }
    }

    private String getEllipsisText(FontRenderer fontRenderer, String text, int maxWidth) {
        if (fontRenderer.getStringWidth(text) <= maxWidth) {
            return text;
        }

        // Добавляем многоточие если текст не помещается
        String ellipsis = "...";
        int ellipsisWidth = fontRenderer.getStringWidth(ellipsis);

        for (int i = text.length() - 1; i > 0; i--) {
            String substring = text.substring(0, i);
            if (fontRenderer.getStringWidth(substring) + ellipsisWidth <= maxWidth) {
                return substring + ellipsis;
            }
        }

        return ellipsis;
    }

    private int lightenColor(int color, int amount) {
        int r = Math.min(255, ((color >> 16) & 0xFF) + amount);
        int g = Math.min(255, ((color >> 8) & 0xFF) + amount);
        int b = Math.min(255, (color & 0xFF) + amount);
        return (r << 16) | (g << 8) | b;
    }

    public boolean isMouseOver(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}