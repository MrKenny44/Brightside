package org.online;

import org.online.rawnetwork.FaultyConnection;

@FunctionalInterface
public interface RemoteGameSequence
{
	void walkThrough(MatchProxy host, MatchProxy client) throws FaultyConnection;
}
