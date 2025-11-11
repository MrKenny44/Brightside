package org.online.rawnetwork;

import java.util.Optional;

public interface NonBlockingConnection extends AutoCloseable
{
	Optional<String> readLine() throws FaultyConnection;

	void sendLine(String line) throws FaultyConnection;

	@Override
	void close() throws FaultyConnection;
}
