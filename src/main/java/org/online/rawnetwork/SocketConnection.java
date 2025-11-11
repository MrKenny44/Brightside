package org.online.rawnetwork;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class SocketConnection implements AutoCloseable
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

	public String readLine() throws FaultyConnection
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
