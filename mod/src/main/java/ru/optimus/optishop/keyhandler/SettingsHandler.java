package ru.optimus.optishop.keyhandler;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minecraft.entity.player.EntityPlayer;

import java.util.function.Predicate;

@Getter
@AllArgsConstructor
public class SettingsHandler {

    private HandlerRunnableKey handler;
    private Predicate<EntityPlayer> predicate;

    public static SettingsHandler of(HandlerRunnableKey handler, Predicate<EntityPlayer> predicate){
        return new SettingsHandler(handler, predicate);
    }
}
