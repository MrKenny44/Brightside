package org.online.rawnetwork;

import org.util.T2;

import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class InMemoryConnection implements Connection
{
	private boolean isClosed = false;
	private final BlockingQueue<Transmission> outbound;
	private final BlockingQueue<Transmission> inbound;

	private InMemoryConnection(
		BlockingQueue<Transmission> inbound,
		BlockingQueue<Transmission> outbound)
	{
		this.outbound = outbound;
		this.inbound = inbound;
	}

	public static T2<InMemoryConnection, InMemoryConnection> createPair()
	{
		var aToB = new LinkedBlockingQueue<Transmission>();
		var bToA = new LinkedBlockingQueue<Transmission>();
		var connectionA = new InMemoryConnection(bToA, aToB);
		var connectionB = new InMemoryConnection(aToB, bToA);

		return new T2<>(connectionA, connectionB);
	}

	@Override
	public Optional<Transmission> read() throws FaultyConnection
	{
		return Optional.ofNullable(inbound.poll());
	}

	@Override
	public Transmission readAwait() throws FaultyConnection
	{
		try
		{
			return inbound.take();
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
	}

	@Override
	public void write(String line) throws FaultyConnection
	{
		try
		{
			outbound.put(new Message(line));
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
			isClosed = true;
			outbound.put(new Fin());
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
	}

	@Override
	public boolean isClosed()
	{
		return isClosed;
	}
}
