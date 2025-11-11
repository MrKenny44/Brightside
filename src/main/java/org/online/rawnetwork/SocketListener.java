package org.online.rawnetwork;

import java.util.ArrayDeque;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class SocketListener implements NonBlockingConnection
{
	private final BlockingQueue<String> receivedMessages = new LinkedBlockingQueue<>();

	private final SocketConnection connection;
	private final Thread thread;
	private final AtomicBoolean connectionIsClosed = new AtomicBoolean(false);
	private Optional<FaultyConnection> encounteredException = Optional.empty();
	private final Object exceptionLock = new Object();

	public SocketListener(SocketConnection connection)
	{
		this.connection = connection;
		this.thread = Thread.startVirtualThread
		(
			() ->
			{
				try(connection)
				{
					String line;
					while((line = connection.readLine()) != null)
					{
						receivedMessages.put(line);
					}
				}
				catch(InterruptedException e)
				{
					Thread.currentThread().interrupt();
					synchronized(exceptionLock)
					{
						encounteredException = Optional.of(new FaultyConnection(e));
					}
				}
				catch(FaultyConnection e)
				{
					synchronized(exceptionLock)
					{
						encounteredException = Optional.of(new FaultyConnection(e));
					}
				}

				connectionIsClosed.set(true);
			}
		);
	}

	@Override
	public Optional<String> readLine() throws FaultyConnection
	{
		throwAnyEncounteredException();
		if(!receivedMessages.isEmpty())
		{
			return Optional.of(receivedMessages.poll());
		}
		else
		{
			return Optional.empty();
		}
	}

	public void sendLine(String line) throws FaultyConnection
	{
		throwAnyEncounteredException();
		connection.sendLine(line);
	}

	public Queue<String> receivedMessages() throws FaultyConnection
	{
		throwAnyEncounteredException();
		var result = new ArrayDeque<String>();
		receivedMessages.drainTo(result);
		return result;
	}

	@Override
	public void close() throws FaultyConnection
	{
		throwAnyEncounteredException();
		connection.close();
		try
		{
			thread.join();
		}
		catch(InterruptedException e)
		{
			Thread.currentThread().interrupt();
			throw new FaultyConnection(e);
		}
	}

	private void throwAnyEncounteredException() throws FaultyConnection
	{
		synchronized(exceptionLock)
		{
			if(encounteredException.isPresent())
			{
				throw encounteredException.get();
			}
		}
	}
}
