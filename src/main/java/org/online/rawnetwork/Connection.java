package org.online.rawnetwork;

import java.util.Optional;

public interface Connection extends AutoCloseable
{
	Optional<Transmission> read() throws FaultyConnection;

	void write(String line) throws FaultyConnection;

	@Override
	void close() throws FaultyConnection;

	boolean isClosed();

	sealed interface Transmission
		permits Message, Fin
	{
		String unwrapLine() throws FaultyConnection;
	}

	record Message(String line) implements Transmission
	{
		public String unwrapLine()
		{
			return line;
		}
	}

	record Fin() implements Transmission
	{
		public String unwrapLine() throws FaultyConnection
		{
			throw new FaultyConnection();
		}
	}
}
