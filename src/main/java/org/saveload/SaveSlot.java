package org.saveload;

import org.model.match.Match;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Optional;

public class SaveSlot
{
	private final int slotNumber;
	private static final int MAX_SLOT = 5;

	private SaveSlot(int slotNumber)
	{
		this.slotNumber = slotNumber;
	}

	public static Optional<SaveSlot> withNumber(int slotNumber)
	{
		if(slotNumber > 0 && slotNumber <= MAX_SLOT)
		{
			return Optional.of(new SaveSlot(slotNumber));
		}
		else
		{
			return Optional.empty();
		}
	}

	public int slotNumber()
	{
		return slotNumber;
	}
}
