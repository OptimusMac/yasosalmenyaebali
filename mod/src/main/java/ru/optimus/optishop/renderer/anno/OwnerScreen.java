package ru.optimus.optishop.renderer.anno;


import net.minecraft.client.gui.GuiScreen;
import ru.optimus.optishop.screen.ComponentableScreen;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface OwnerScreen {

    Class<? extends ComponentableScreen> screen();
}
