package org.online.rawnetwork;

import org.util.T2;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

public class SocketConnection implements Connection
{
	private final Socket socket;
	private final BufferedReader reader;
	private final PrintWriter writer;

	public SocketConnection(Socket socket) throws FaultyConnection
	{
		this.socket = socket;
		try
		{
			this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
			this.writer = new PrintWriter(socket.getOutputStream(), true);
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	public static T2<SocketConnection, SocketConnection> createLocalPair() throws FaultyConnection
	{
		try(var serverSocket = new ServerSocket(0))
		{
			var port = serverSocket.getLocalPort();

			AtomicReference<SocketConnection> clientToServer = new AtomicReference<>();
			AtomicReference<FaultyConnection> exception = new AtomicReference<>();

			var clientConnectsToServer = new Thread(() ->
			{
				try
				{
					clientToServer.set(new SocketConnection(new Socket("127.0.0.1", port)));
				}
				catch(FaultyConnection e)
				{
					exception.set(e);
				}
				catch(IOException e)
				{
					exception.set(new FaultyConnection(e));
				}
			});

			clientConnectsToServer.start();

			var serverToClient = new SocketConnection(serverSocket.accept());

			clientConnectsToServer.join();

			var encounteredException = exception.get();

			if(encounteredException != null)
			{
				throw encounteredException;
			}
			else
			{
				return new T2<>(serverToClient, clientToServer.get());
			}
		}
		catch(IOException | InterruptedException e)
		{
			throw new FaultyConnection(e);
		}
	}

	@Override
	public Optional<String> readLine() throws FaultyConnection
	{
		return Optional.ofNullable(awaitLineOrClosingNull());
	}

	@Override
	public String awaitLineOrClosingNull() throws FaultyConnection
	{
		try
		{
			return reader.readLine();
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	@Override
	public void sendLine(String line)
	{
		writer.println(line);
	}

	@Override
	public void close() throws FaultyConnection
	{
		try
		{
			reader.close();
			writer.close();
			socket.close();
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}
}
