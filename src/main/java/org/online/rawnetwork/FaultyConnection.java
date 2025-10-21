package org.online.rawnetwork;

public class FaultyConnection extends Exception
{
	public FaultyConnection()
	{
		super();
	}

	public FaultyConnection(String message)
	{
		super(message);
	}

	public FaultyConnection(Exception cause)
	{
		super(cause);
	}

	public FaultyConnection(String message, Exception cause)
	{
		super(message, cause);
	}
}
