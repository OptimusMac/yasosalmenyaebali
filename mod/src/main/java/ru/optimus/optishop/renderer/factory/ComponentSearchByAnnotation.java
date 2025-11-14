package ru.optimus.optishop.renderer.factory;

import lombok.SneakyThrows;
import org.reflections.Reflections;
import ru.optimus.optishop.renderer.RendererComponent;
import ru.optimus.optishop.renderer.anno.OwnerScreen;
import ru.optimus.optishop.screen.ComponentableScreen;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Set;

public class ComponentSearchByAnnotation {


    @SneakyThrows
    public static void search() {

        Set<Class<?>> findComponents = findAnnotatedClasses("ru.optimus.optishop.renderer.components", OwnerScreen.class);

        for (Class<?> findComponent : findComponents) {
            OwnerScreen ownerScreen = findComponent.getAnnotation(OwnerScreen.class);

            Class<? extends ComponentableScreen> screenClass = ownerScreen.screen();

            Method method = screenClass.getMethod("push", RendererComponent.class);
            method.invoke(null, findComponent.getConstructor().newInstance());
        }

    }


    public static Set<Class<?>> findAnnotatedClasses(String packageName, Class<? extends Annotation> annotation) {
        Reflections reflections = new Reflections(packageName);
        return reflections.getTypesAnnotatedWith(annotation);
    }
}
