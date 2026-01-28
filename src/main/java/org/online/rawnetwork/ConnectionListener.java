package org.online.rawnetwork;

import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConnectionListener implements Connection
{
	private final BlockingQueue<Transmission> receivedMessages = new LinkedBlockingQueue<>();

	private boolean isClosed = false;
	private final Connection connection;
	private final Thread thread;
	private final BlockingQueue<FaultyConnection> encounteredException
		= new ArrayBlockingQueue<>(1);

	public ConnectionListener(Connection connection)
	{
		this.connection = connection;
		this.thread = Thread.startVirtualThread
		(
			() ->
			{
				try
				{
					while(!connection.isClosed())
					{
						var received = connection.read();
						if(received.isPresent())
						{
							receivedMessages.put(received.get());
						}
					}
				}
				catch(InterruptedException e)
				{
					Thread.currentThread().interrupt();
					encounteredException.offer(new FaultyConnection(e));
				}
				catch(FaultyConnection e)
				{
					encounteredException.offer(new FaultyConnection(e));
				}
			}
		);
	}

	@Override
	public Optional<Transmission> read() throws FaultyConnection
	{
		if(isClosed())
		{
			return Optional.empty();
		}
		else
		{
			throwAnyEncounteredException();
			return Optional.ofNullable(receivedMessages.poll());
		}
	}

	@Override
	public void write(String line) throws FaultyConnection
	{
		if(!isClosed())
		{
			throwAnyEncounteredException();
			connection.write(line);
		}
	}

	@Override
	public void close() throws FaultyConnection
	{
		// A detail about the order to keep in mind here:
		// closing the internal connection can cause the thread above, if blocking while reading it,
		// to throw a FaultyConnection.
		// So here, at first we...
		throwAnyEncounteredException();
		// And only then, we...
		connection.close();
		// That's because we only care about _preexisting_ exceptions,
		// not the one we caused by closing.

		try
		{
			thread.join();
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}

		isClosed = true;
	}

	@Override
	public boolean isClosed()
	{
		return isClosed;
	}

	private void throwAnyEncounteredException() throws FaultyConnection
	{
		var exception = encounteredException.poll();
		if(exception != null)
		{
			throw exception;
		}
	}
}
