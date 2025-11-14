package ru.optimus.optishop.renderer;

import lombok.Data;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

@Data
public abstract class RendererComponent {

    protected final Minecraft mc = Minecraft.getMinecraft();
    private ScaledResolution scaledResolution;

    abstract public void render(int mouseX, int mouseY);

    public void renderHoverIfHover(int mouseX, int mouseY) {
        if (isHover(mouseX, mouseY)) {
            RendererCallback rendererCallback = onHover();
            if (rendererCallback != null) {
                rendererCallback.callback();
            }
        }
    }

    public boolean isHover(int mouseX, int mouseY) {
        return mouseX >= getSettingsComponent().getX() && mouseX <= getSettingsComponent().getX() + getSettingsComponent().getWidth() &&
                mouseY >= getSettingsComponent().getY() && mouseY <= getSettingsComponent().getY() + getSettingsComponent().getHeight();
    }

    public abstract RendererCallback onHover();

    public void updatePosition(IPositionComponent iPositionComponent) {
        IPositionComponent.ComponentPos componentPos = iPositionComponent.getPosition(this);
        componentPos.update(this);
    }

    public abstract SettingsComponent getSettingsComponent();

    public ScaledResolution buildScaledResolution() {

        if (scaledResolution.getScaledWidth() != mc.displayWidth ||
                scaledResolution.getScaledHeight() != mc.displayHeight) {
            scaledResolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        }

        return scaledResolution;
    }

}
