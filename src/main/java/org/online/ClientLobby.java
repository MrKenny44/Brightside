package org.online;

import org.de_serialization.DeSerializer;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.SocketConnection;

import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;
import java.util.List;
import java.util.Optional;

public non-sealed class ClientLobby implements Lobby
{
	private final DeSerializer deSerializer = new DeSerializer();
	private Optional<Integer> ownID = Optional.empty();
	private List<String> players = List.of();
	private final Connection connection;
	private boolean isDone = false;

	public ClientLobby(InetAddress hostIPAddress, int hostPort, String name) throws FaultyConnection
	{
		try
		{
			connection = new ConnectionListener(
				new SocketConnection(
					new Socket(hostIPAddress, hostPort)));
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}

		var clientHello = deSerializer.serialize(new ClientHello(name), ClientHello.class);
		connection.write(clientHello);
	}

	@Override
	public void refreshRemote() throws FaultyConnection
	{
		// Whatever messages we receive after we're done,
		// They're not for us to consume.
		// They're for the ensuing ClientMatch.
		if(isDone)
		{
			return;
		}
		var received = connection.read();
		if(received.isPresent())
		{
			switch(received.get())
			{
				case Connection.Message(var line) -> processMessage(line);
				case Connection.Fin() -> throw new FaultyConnection();
			}
		}
	}

	private void processMessage(String line) throws FaultyConnection
	{
		var command = deSerializer.deserialize(line, CommandForClientLobby.class);
		switch(command)
		{
			case CommandToAssignID(var id) -> ownID = Optional.of(id);
			case CommandToUpdatePlayerList(var receivedPlayers) ->
			{
				if(ownID.isPresent())
				{
					this.players = receivedPlayers;
				}
				else
				{
					throw new FaultyConnection("Received commands out of order.");
				}
			}
			case CommandToStartMatch() ->
			{
				if(ownID.isPresent())
				{
					this.isDone = true;
				}
				else
				{
					throw new FaultyConnection("Received commands out of order.");
				}
			}
		}
	}

	@Override
	public List<String> allPlayers()
	{
		return players;
	}

	public Optional<ClientMatch> startMatch() throws FaultyConnection
	{
		if(ownID.isPresent() && isDone)
		{
			var clientMatch = new ClientMatch(ownID.get(), connection);
			return Optional.of(clientMatch);
		}
		else
		{
			return Optional.empty();
		}
	}
}
