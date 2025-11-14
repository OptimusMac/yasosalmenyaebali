package ru.optimus.optishop.user;

import lombok.Data;
import net.minecraft.client.multiplayer.ServerData;
import ru.optimus.optishop.mapper.ServerDataMapped;

import java.time.Instant;

@Data
public class User {
    private String username;
    private Instant joinTime;
    private String transactionId;
    private ServerDataMapped serverData;

    public static User create(String username, ServerData serverData) {
        User user = new User();
        user.setUsername(username);
        user.setJoinTime(Instant.now());
        user.setServerData(ServerDataMapped.of(serverData));
        return user;
    }
}