package org.online;

import org.de_serialization.DeSerializer;
import org.model.player.HumanPlayer;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Lobby implements AutoCloseable
{
	private final ServerSocket serverSocket;
	private final BlockingQueue<Socket> socketsAccepted;
	private final Thread thread;
	private final Map<HumanPlayer, Connection> playersConnected = new HashMap<>();
	private final DeSerializer deSerializer = new DeSerializer();
	private final int maxPlayersToAccept;
	private int nextID;

	public Lobby(int maxPlayersToAccept, HumanPlayer host, int startingID) throws FaultyConnection
	{
		this.maxPlayersToAccept = maxPlayersToAccept;
		try
		{
			serverSocket = new ServerSocket(0);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}

		this.nextID = startingID;
		socketsAccepted = new ArrayBlockingQueue<>(Math.max(1, maxPlayersToAccept));
		thread = Thread.startVirtualThread(() -> acceptIncomingSockets(maxPlayersToAccept));
		playersConnected.put(host, null);
	}

	private void acceptIncomingSockets(int max)
	{
		var numberOfSocketsAccepted = 0;

		try(serverSocket)
		{
			while(numberOfSocketsAccepted < max && socketsAccepted.offer(serverSocket.accept()))
			{
				numberOfSocketsAccepted += 1;
			}
		}
		catch(IOException _)
		{
		}
	}

	public int port()
	{
		return serverSocket.getLocalPort();
	}

	public void refreshRemote()
	{
		Socket socket;
		while((socket = socketsAccepted.poll()) != null)
		{
			try
			{
				var connection = new ConnectionListener(new SocketConnection(socket));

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
						var clientID = nextID;
						nextID += 1;

						var clientName = clientHello.name();
						var newPlayer
							= new HumanPlayer(clientID, clientName);

						var commandToAssignID = new CommandToAssignID(clientID);
						var commandAsMessage
							= deSerializer.serialize(commandToAssignID, CommandForClient.class);

						connection.write(commandAsMessage);

						playersConnected.put(newPlayer, connection);
					}
				}
			}
			catch(FaultyConnection _)
			{
			}
		}
	}

	public Map<HumanPlayer, Connection> playersConnected()
	{
		return playersConnected;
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

	public boolean allPlayersConnected()
	{
		int withoutHost = 1;
		return this.maxPlayersToAccept == playersConnected.size() - withoutHost;
	}

	public int lobbySize()
	{
		return this.maxPlayersToAccept + 1;
	}
}
