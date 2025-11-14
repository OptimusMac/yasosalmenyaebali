package ru.optimus.optishop.keyhandler;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;
import ru.optimus.optishop.screen.ShopGuiScreen;

public class KeysRegister extends RegistryHandlerKey {

    public KeysRegister() {
        this.register(new KeyBinding("key.optishop.open", Keyboard.KEY_F4, "key.categories.optishop"),
                SettingsHandler.of(player -> {
                    Minecraft.getMinecraft().displayGuiScreen(new ShopGuiScreen());
                    }, player -> Minecraft.getMinecraft().currentScreen == null)

        ).complete();


        MinecraftForge.EVENT_BUS.register(this);
        FMLCommonHandler.instance().bus().register(this);


    }


    @SubscribeEvent
    public void onInput(InputEvent.KeyInputEvent event) {
        this.match();
    }
}
