package ru.optimus.optishop.renderer.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import ru.optimus.optishop.renderer.RendererCallback;
import ru.optimus.optishop.renderer.RendererComponent;
import ru.optimus.optishop.renderer.SettingsComponent;
import ru.optimus.optishop.renderer.anno.OwnerScreen;
import ru.optimus.optishop.screen.ShopGuiScreen;

@OwnerScreen(screen = ShopGuiScreen.class)
public class ComponentSearch extends RendererComponent {
    @Override
    public void render(int mouseX, int mouseY) {

        SettingsComponent settingsComponent = getSettingsComponent();
        ShopGuiScreen.drawRect(
                settingsComponent.getX(),
                settingsComponent.getY(),
                settingsComponent.getX() + settingsComponent.getWidth(),
                settingsComponent.getY() + settingsComponent.getHeight(),
                0xBC000000
        );
    }

    @Override
    public RendererCallback onHover() {
        return () -> {
            Minecraft.getMinecraft().thePlayer.worldObj.setWorldTime(System.currentTimeMillis() % 3600);
        };
    }

    @Override
    public SettingsComponent getSettingsComponent() {
        ScaledResolution scaledResolution = buildScaledResolution();
        int width = 200;
        int height = 300;
        int x = scaledResolution.getScaledWidth() / 2 - width / 2;
        int y = scaledResolution.getScaledHeight() / 2 - height / 2;
        return new SettingsComponent(x, y, width, height);
    }
}
