package ru.optimus.optishop.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import ru.optimus.optishop.dto.BroadcastMessage;
import ru.optimus.optishop.dto.MessageDto;
import ru.optimus.optishop.dto.ResponseDto;
import ru.optimus.optishop.service.TokenService;

import java.nio.file.AccessDeniedException;
import java.security.Principal;

@Controller
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public WebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Получение сообщения от клиента
    @MessageMapping("/user/message")
    public void handleUserMessage(@Payload MessageDto message, Principal principal) {
        String username = principal.getName();

        System.out.println("Received message from " + username + ": " + message.getContent());

        messagingTemplate.convertAndSendToUser(
                username,
                "/queue/messages",
                new ResponseDto("Server received: " + message.getContent())
        );
    }

//    // Запрос данных магазина
//    @MessageMapping("/shop/request")
//    public void handleShopRequest(Principal principal) {
//        String username = principal.getName();
//
//        // Здесь логика получения данных магазина для пользователя
//        List<ShopItem> items = getShopItems(username);
//
//        messagingTemplate.convertAndSendToUser(
//                username,
//                "/queue/shop-data",
//                items
//        );
//    }
//
//    private List<ShopItem> getShopItems(String username) {
//        // Заглушка - вернем тестовые данные
//        return Arrays.asList(
//                new ShopItem("Sword", 100),
//                new ShopItem("Shield", 150),
//                new ShopItem("Potion", 50)
//        );
//    }
}