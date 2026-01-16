package org.online;

import org.de_serialization.DeSerializer;
import org.model.match.Setup;
import org.model.player.HumanPlayer;
import org.model.player.Player;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public non-sealed class HostLobby implements AutoCloseable, Lobby
{
	private final ServerSocket serverSocket;
	private final BlockingQueue<Connection> connectionsAccepted;
	private final Thread thread;
	private Setup setup;
	private final DeSerializer deSerializer = new DeSerializer();
	private final int maxPlayersToAccept;
	private final Map<Integer, Connection> clientAssociations = new HashMap<>();
	private final int hostID;

	public HostLobby(int maxPlayersToAccept, Setup setup) throws FaultyConnection
	{
		this.maxPlayersToAccept = maxPlayersToAccept;

		this.hostID = setup.nextPlayerID();
		var hostPlayer = new HumanPlayer(hostID, "Host");
		this.setup = setup.withHumanPlayers(hostPlayer);

		try
		{
			serverSocket = new ServerSocket(0);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}

		connectionsAccepted = new ArrayBlockingQueue<>(Math.max(1, maxPlayersToAccept));
		thread = Thread.startVirtualThread(() -> acceptIncomingSockets(maxPlayersToAccept));
	}

	private void acceptIncomingSockets(int max)
	{
		var numberOfSocketsAccepted = 0;

		try(serverSocket)
		{
			while(numberOfSocketsAccepted < max
				&& connectionsAccepted.offer(
					new ConnectionListener(
						new SocketConnection(serverSocket.accept()))))
			{
				numberOfSocketsAccepted += 1;
			}
		}
		catch(IOException | FaultyConnection _)
		{
		}
	}

	public int port()
	{
		return serverSocket.getLocalPort();
	}

	@Override
	public void refreshRemote()
	{
		Connection connection;
		while((connection = connectionsAccepted.poll()) != null)
		{
			try
			{
				Optional<Connection.Transmission> firstLineReceived = Optional.empty();
				while(firstLineReceived.isEmpty())
				{
					firstLineReceived = connection.read();
				}

				switch(firstLineReceived.get())
				{
					case Connection.Fin _ -> throw new FaultyConnection();
					case Connection.Message(var line) ->
					{
						var clientHello
							= deSerializer.deserialize(line, ClientHello.class);

						var clientID = setup.nextPlayerID();

						var clientName = clientHello.name();
						var newPlayer
							= new HumanPlayer(clientID, clientName);

						var commandToAssignID = new CommandToAssignID(clientID);
						var commandAsMessage
							= deSerializer
								.serialize(commandToAssignID, CommandForClientLobby.class);

						connection.write(commandAsMessage);

						setup = setup.withHumanPlayers(newPlayer);
						var playerListCommand = deSerializer.serialize(
							new CommandToUpdatePlayerList(
								setup.allPlayers().stream().map(Player::name).toList()),
							CommandForClientLobby.class);

						clientAssociations.put(clientID, connection);
						for(var clientConnection : clientAssociations.values())
						{
							clientConnection.write(playerListCommand);
						}

					}
				}
			}
			catch(FaultyConnection _)
			{
			}
		}
	}

	public List<String> allPlayers()
	{
		return setup.allPlayers().stream().map(Player::name).toList();
	}

	public HostMatch startMatch()
	{
		for(var clientConnection : clientAssociations.values())
		{
			var commandToStart
				= deSerializer.serialize(new CommandToStartMatch(), CommandForClientLobby.class);
			try
			{
				clientConnection.write(commandToStart);
			}
			catch(FaultyConnection _)
			{
			}
		}

		var hostMatch = new HostMatch(setup.build(), hostID);

		for(var clientAssociation : clientAssociations.entrySet())
		{
			hostMatch = hostMatch.connectToClient(
				clientAssociation.getKey(),
				clientAssociation.getValue());
		}

		return hostMatch;
	}

	@Override
	public void close() throws FaultyConnection
	{
		try
		{
			serverSocket.close();
			thread.join();
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	public boolean allPlayersAreConnected()
	{
		return this.maxPlayersToAccept == clientAssociations.size();
	}

	public int numberOfConnectedClients()
	{
		return clientAssociations.size();
	}
}
