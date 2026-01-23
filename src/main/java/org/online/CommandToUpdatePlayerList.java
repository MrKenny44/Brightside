package org.online;

import java.util.List;

public record CommandToUpdatePlayerList(List<String> players) implements CommandForClientLobby
{
}
