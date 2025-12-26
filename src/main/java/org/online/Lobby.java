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
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Lobby implements AutoCloseable
{
	private final ServerSocket serverSocket;
	private final BlockingQueue<Socket> socketsAccepted;
	private final Thread thread;
	private final Map<HumanPlayer, Connection> playersConnected = new HashMap<>();
	private final DeSerializer deSerializer = new DeSerializer();

	public Lobby(int maxPlayers) throws FaultyConnection
	{
		try
		{
			serverSocket = new ServerSocket(0);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}

		socketsAccepted = new ArrayBlockingQueue<>(maxPlayers);
		thread = Thread.startVirtualThread(() -> acceptIncomingSockets(maxPlayers));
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

	public void refreshRemote() throws FaultyConnection
	{
		while(!socketsAccepted.isEmpty())
		{
			Socket socket;
			Connection connection;
			try
			{
				socket = socketsAccepted.take();
				connection = new ConnectionListener(new SocketConnection(socket));
			}
			catch(InterruptedException e)
			{
				Thread.currentThread().interrupt();
				throw new FaultyConnection(e);
			}
			catch(FaultyConnection _)
			{
				continue;
			}

			var firstLineReceived = connection.awaitLineOrClosingNull();
			if(firstLineReceived == null)
			{
				continue;
			}

			var clientHello
				= deSerializer.deserialize(firstLineReceived, ClientHello.class);
			var clientID = playersConnected.size() + 1;

			var clientName = clientHello.name();
			var newPlayer
				= new HumanPlayer(clientID, clientName);

			playersConnected.put(newPlayer, connection);

			var commandToAssignID = new CommandToAssignID(clientID);
			var commandAsMessage
				= deSerializer.serialize(commandToAssignID, CommandForClient.class);

			connection.sendLine(commandAsMessage);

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
}
