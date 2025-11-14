package ru.optimus.optishop.keyhandler;

import cpw.mods.fml.client.registry.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;

public abstract class RegistryHandlerKey {

    private final HashMap<KeyBinding, SettingsHandler> bindings = new HashMap<>();

    protected RegistryHandlerKey register(KeyBinding keyBinding, SettingsHandler settingsHandler){
        this.bindings.put(keyBinding, settingsHandler);
        return this;
    }


    public void complete(){
        bindings.forEach((keyBinding, handlerRunnableKey) -> ClientRegistry.registerKeyBinding(keyBinding));
    }


    public void match(){
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        bindings.forEach((keyBinding, settingsHandler) -> {
            if(keyBinding.isPressed()){
                if(settingsHandler.getPredicate().test(player)) {
                    settingsHandler.getHandler().handle(player);
                }
            }
        });
    }

}
