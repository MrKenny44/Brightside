package org.saveload;

import org.model.match.Match;
import org.util.UnderConstruction;

import javax.naming.OperationNotSupportedException;

//TODO: Javadoc
public class DummyPersistence implements Persistence
{
	@Override
	public boolean saveSlot(SaveSlot slot, Match match)
	{
		throw new UnderConstruction();
	}

	@Override
	public boolean saveSlot(String identifier, Match match)
	{
		return true;
	}

	@Override
	public Match loadSlot(String identifier)
	{
		throw new RuntimeException(new OperationNotSupportedException());
	}

	@Override
	public boolean deleteSlot(String identifier)
	{
		return true;
	}

	@Override
	public boolean saveFile(String identifier, Match match)
	{
		return true;
	}

	@Override
	public Match loadFile(String identifier)
	{
		throw new RuntimeException(new OperationNotSupportedException());
	}

	@Override
	public boolean deleteFile(String identifier)
	{
		return true;
	}
}
