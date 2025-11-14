package ru.optimus.optishop.screen;

import net.minecraft.client.gui.GuiScreen;
import ru.optimus.optishop.renderer.RendererComponent;

import java.util.ArrayList;
import java.util.Collection;

public class ComponentableScreen extends GuiScreen {

    private static final Collection<RendererComponent> components = new ArrayList<>();

    public static <T extends RendererComponent> void push(T component){
        components.add(component);
    }

    public void renderAll(int mouseX, int mouseY){
        components.forEach(rendererComponent -> rendererComponent.render(mouseX, mouseY));
    }
    public void renderHoverIfHover(int mouseX, int mouseY){
        components.forEach(rendererComponent -> rendererComponent.renderHoverIfHover(mouseX, mouseY));

    }
}
