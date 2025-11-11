package org.online.rawnetwork;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Optional;

public class SocketConnection implements Connection
{
	private final Socket socket;
	private final BufferedReader reader;
	private final PrintWriter writer;


	public SocketConnection(Socket socket) throws IOException
	{
		this.socket = socket;
		this.reader = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
		this.writer = new PrintWriter(socket.getOutputStream(), true);
	}

	@Override
	public Optional<String> readLine() throws FaultyConnection
	{
		return Optional.of(awaitLineOrClosingNull());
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

	public void sendLine(String line)
	{
		writer.println(line);
	}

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
