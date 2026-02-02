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
		var sockets = createLocalSocketPair();
		return new T2<>(new SocketConnection(sockets.e1()), new SocketConnection(sockets.e2()));
	}

	public static T2<Socket, Socket> createLocalSocketPair() throws FaultyConnection
	{
		try(var serverSocket = new ServerSocket(0))
		{
			var port = serverSocket.getLocalPort();

			AtomicReference<Socket> clientToServer = new AtomicReference<>();
			AtomicReference<FaultyConnection> exception = new AtomicReference<>();

			var clientConnectsToServer = new Thread(() ->
			{
				try
				{
					clientToServer.set(new Socket("127.0.0.1", port));
				}
				catch(IOException e)
				{
					exception.set(new FaultyConnection(e));
				}
			});

			clientConnectsToServer.start();

			var serverToClient = serverSocket.accept();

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
	public Optional<Transmission> read() throws FaultyConnection
	{
		if(isClosed())
		{
			return Optional.empty();
		}

		String received;
		try
		{
			received = reader.readLine();
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}

		if(received == null)
		{
			return Optional.of(new Fin());
		}
		else
		{
			return Optional.of(new Message(received));
		}
	}

	@Override
	public void write(String line)
	{
		if(!isClosed())
		{
			writer.println(line);
		}
	}

	@Override
	public void close() throws FaultyConnection
	{
		try
		{
			// Do NOT try to close the reader or writer here.
			// For one, they are closed automatically when the socket is closed.
			// But also, when you close the reader before the socket,
			// any thread blocking on a read operation
			// will continue to block.
			// BUT it will no longer throw when the socket is then closed.
			// So it can NEVER get out of that read.
			socket.close();
		}
		catch(IOException e)
		{
			throw new FaultyConnection(e);
		}
	}

	@Override
	public boolean isClosed()
	{
		return socket.isClosed();
	}
}
