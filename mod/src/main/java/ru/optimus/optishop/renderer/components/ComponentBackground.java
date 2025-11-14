package ru.optimus.optishop.renderer.components;


import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;
import ru.optimus.optishop.cache.CacheResources;
import ru.optimus.optishop.renderer.RendererCallback;
import ru.optimus.optishop.renderer.RendererComponent;
import ru.optimus.optishop.renderer.SettingsComponent;
import ru.optimus.optishop.renderer.anno.OwnerScreen;
import ru.optimus.optishop.screen.ShopGuiScreen;

@OwnerScreen(screen = ShopGuiScreen.class)
public class ComponentBackground extends RendererComponent {


    @Override
    public void render(int mouseX, int mouseY) {
        int x = getSettingsComponent().getX();
        int y = getSettingsComponent().getY();

        GL11.glPushMatrix();

        boolean wasBlendEnabled = GL11.glGetBoolean(GL11.GL_BLEND);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        float alpha = 0.6f;
        GL11.glColor4f(1, 1, 1, alpha);

        mc.renderEngine.bindTexture(CacheResources.findResource("store_bg"));
        ShopGuiScreen.func_146110_a(x, y, 0, 0,
                getSettingsComponent().getWidth(), getSettingsComponent().getHeight(),
                getSettingsComponent().getWidth(), getSettingsComponent().getHeight());

        if (!wasBlendEnabled) {
            GL11.glDisable(GL11.GL_BLEND);
        }

        GL11.glPopMatrix();
    }




    @Override
    public RendererCallback onHover() {
        return null;
    }

    @Override
    public SettingsComponent getSettingsComponent() {
        ScaledResolution scaledResolution = buildScaledResolution();
        int width = 1463;
        int height = 859;
        int x = scaledResolution.getScaledWidth() / 2 - width / 2;
        int y = scaledResolution.getScaledHeight() / 2 - height / 2;
        return new SettingsComponent(x, y, width, height);
    }
}
