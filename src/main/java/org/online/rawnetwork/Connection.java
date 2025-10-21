package org.online.rawnetwork;

public interface Connection extends AutoCloseable
{
	String readLine() throws FaultyConnection;

	void sendLine(String line) throws FaultyConnection;

	@Override
	void close() throws FaultyConnection;
}
