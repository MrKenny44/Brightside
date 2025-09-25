package org.saveload;

import org.model.match.Match;
import org.util.UnderConstruction;

import javax.naming.OperationNotSupportedException;

//TODO: Javadoc
public class DummyPersistence implements Persistence
{

	@Override
	public boolean save(Match match)
	{
		return true;
	}

	@Override
	public Match load()
	{
		throw new UnsupportedOperationException();
	}

	@Override
	public boolean delete()
	{
		return true;
	}

	@Override
	public boolean exists()
	{
		return true;
	}
}
