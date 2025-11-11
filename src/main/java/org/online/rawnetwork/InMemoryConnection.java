package org.online.rawnetwork;

import org.util.T2;

import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class InMemoryConnection implements Connection
{
	private final BlockingQueue<Message> outbound;
	private final BlockingQueue<Message> inbound;

	private InMemoryConnection(BlockingQueue<Message> inbound, BlockingQueue<Message> outbound)
	{
		this.outbound = outbound;
		this.inbound = inbound;
	}

	public static T2<InMemoryConnection, InMemoryConnection> createPair()
	{
		var aToB = new LinkedBlockingQueue<Message>();
		var bToA = new LinkedBlockingQueue<Message>();
		var connectionA = new InMemoryConnection(bToA, aToB);
		var connectionB = new InMemoryConnection(aToB, bToA);

		return new T2<>(connectionA, connectionB);
	}

	@Override
	public Optional<String> readLine() throws FaultyConnection
	{
		if(!inbound.isEmpty())
		{
			return Optional.ofNullable(awaitLineOrClosingNull());
		}
		else
		{
			return Optional.empty();
		}
	}

	@Override
	public String awaitLineOrClosingNull() throws FaultyConnection
	{
		try
		{
			return inbound.take().orElseNull();
		}
		catch(InterruptedException _)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection();
		}
	}

	@Override
	public void sendLine(String line) throws FaultyConnection
	{
		try
		{
			outbound.put(new ActualMessage(line));
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
	}

	@Override
	public void close() throws FaultyConnection
	{
		try
		{
			// This is counterintuitive, but very important.
			// To close the connection, you don't send FIN to the other end.
			// You send it to yourself!
			// This way, the FIN is guaranteed to be the last message received here,
			// so that joining a thread listening on this connection
			// necessarily flushes it completely.
			inbound.put(new Fin());
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
	}

	private sealed interface Message
		permits ActualMessage, Fin
	{
		String orElseNull();
	}

	private record ActualMessage(String content) implements Message
	{
		public String orElseNull()
		{
			return content;
		}
	}

	private record Fin() implements Message
	{
		public String orElseNull()
		{
			return null;
		}
	}
}
