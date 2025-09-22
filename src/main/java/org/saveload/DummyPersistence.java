package org.saveload;

import org.model.match.Match;

import javax.naming.OperationNotSupportedException;

//TODO: Javadoc
public class DummyPersistence implements Persistence
{
	@Override
	public boolean save(String identifier, Match match)
	{
		return true;
	}

	@Override
	public Match load(String identifier)
	{
		throw new RuntimeException(new OperationNotSupportedException());
	}

	@Override
	public boolean delete(String identifier)
	{
		return true;
	}
}
