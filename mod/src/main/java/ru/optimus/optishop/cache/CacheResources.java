package ru.optimus.optishop.cache;

import net.minecraft.util.ResourceLocation;

import java.util.HashMap;

public class CacheResources {

    private static final HashMap<String, ResourceLocation> resources = new HashMap<>();


    public static ResourceLocation findResource(String name) {
        return resources.computeIfAbsent(name, (key) -> new ResourceLocation("optishop", "textures/gui/" + name + ".png"));
    }
}
