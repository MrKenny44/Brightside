package org.online;

import org.model.player.Player;

import java.util.List;

public record CommandToUpdatePlayerList(List<String> players) implements CommandForClientLobby
{
}
