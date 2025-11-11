package org.online.rawnetwork;

import java.util.Optional;

public interface Connection extends AutoCloseable
{
	Optional<String> readLine() throws FaultyConnection;

	String awaitLineOrClosingNull() throws FaultyConnection;

	void sendLine(String line) throws FaultyConnection;

	@Override
	void close() throws FaultyConnection;
}
