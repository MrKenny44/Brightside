package org.online;

import org.de_serialization.DeSerializer;
import org.model.player.HumanPlayer;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.HashMap;
import java.util.Map;

public class Lobby implements AutoCloseable
{
	private final ServerSocket serverSocket;
	private final Map<HumanPlayer, Connection> players = new HashMap<>();
	private final int expectedPlayerCount;
	private final DeSerializer deSerializer = new DeSerializer();

	public Lobby(int expectedPlayerCount) throws FaultyConnection
	{
		this.expectedPlayerCount = expectedPlayerCount;

		try
		{
			this.serverSocket = new ServerSocket(0);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	public int port()
	{
		return serverSocket.getLocalPort();
	}

	public Map<HumanPlayer, Connection> awaitAllPlayers() throws FaultyConnection
	{
		try
		{

			while(players.size() < expectedPlayerCount)
			{
				var newSocket = serverSocket.accept();
				var newConnection = new ConnectionListener(new SocketConnection(newSocket));
				var firstLineReceived = newConnection.awaitLineOrClosingNull();
				if(firstLineReceived == null)
				{
					continue;
				}

				var clientHello
					= deSerializer.deserialize(firstLineReceived, ClientHello.class);
				var clientID = players.size() + 1;

				var clientName = clientHello.name();
				var newPlayer
					= new HumanPlayer(clientID, clientName);

				players.put(newPlayer, newConnection);

				var commandToAssignID = new CommandToAssignID(clientID);
				var commandAsMessage
					= deSerializer.serialize(commandToAssignID, CommandForClient.class);

				newConnection.sendLine(commandAsMessage);
			}

			return players;

		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	public void close() throws FaultyConnection
	{
		try
		{
			serverSocket.close();
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}
}
