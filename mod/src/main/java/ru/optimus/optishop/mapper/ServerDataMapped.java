package ru.optimus.optishop.mapper;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.client.multiplayer.ServerData;

@Data
@AllArgsConstructor
public class ServerDataMapped {

    private String name;
    private String ip;
    private String gameVersion;

    public static ServerDataMapped of(ServerData serverData){
        return new ServerDataMapped(serverData.serverName, serverData.serverIP, serverData.gameVersion);
    }
}
