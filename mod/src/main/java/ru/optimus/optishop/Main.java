package ru.optimus.optishop;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraftforge.common.MinecraftForge;
import ru.optimus.optishop.api.ShopApiClient;
import ru.optimus.optishop.api.impl.RestShopApiClient;
import ru.optimus.optishop.keyhandler.KeysRegister;
import ru.optimus.optishop.renderer.factory.ComponentSearchByAnnotation;
import ru.optimus.optishop.service.UserRegistrationService;
import ru.optimus.optishop.ws.WebSocketWrapper;

@Mod(modid = "optishop", name = "OptimusShop", version = "1.0.0")
public class Main {

    @Getter
    private UserRegistrationService userService;
    private boolean playerLoggedIn = false;

    @Mod.Instance("optishop")
    @Getter
    public static Main instance;

    @Getter
    private WebSocketWrapper webSocketWrapper;


    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if(FMLCommonHandler.instance().getSide().isClient()) {
            System.out.println("OptimusShop is loading!");
            initializeServices();
            MinecraftForge.EVENT_BUS.register(this);
            FMLCommonHandler.instance().bus().register(this);
            this.webSocketWrapper = new WebSocketWrapper();
            new KeysRegister();
            ComponentSearchByAnnotation.search();
        }
    }

    private void initializeServices() {
        ShopApiClient apiClient = new RestShopApiClient();
        this.userService = new UserRegistrationService(apiClient);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (Minecraft.getMinecraft().thePlayer != null && !playerLoggedIn) {
                playerLoggedIn = true;
                onPlayerJoinWorld();
            } else if (Minecraft.getMinecraft().thePlayer == null && playerLoggedIn) {
                playerLoggedIn = false;
            }
        }

        if(Minecraft.getMinecraft().thePlayer == null && webSocketWrapper.isConnected()){
            webSocketWrapper.logout();
        }
    }

    private void onPlayerJoinWorld() {
        try {
            if (userService.isServerAvailable()) {
                String username = Minecraft.getMinecraft().getSession().getUsername();
                ServerData serverData = ReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(), "currentServerData", "field_71422_O", "K");

                userService.registerUser(username, serverData);
                System.out.println("User successfully registered with shop server");
            }
        } catch (Exception e) {
            System.err.println("Failed to register user: " + e.getMessage());
            e.printStackTrace();
        }
    }
}