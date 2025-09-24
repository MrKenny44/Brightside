package org.saveload;

import org.de_serialization.DeSerializer;
import org.model.match.Match;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

public class AutoSaving
{

	public static void autoSave(Match match)
	{
		var deSerializer = new DeSerializer();
		String matchJson = deSerializer.serialize(match);
		try
		{
			File directory = new File(Persistence.SAVE_FOLDER);
			if (!directory.exists() && !directory.mkdirs())
			{
				throw new FileNotFoundException(
					"Could not create folder: " + Persistence.SAVE_FOLDER);
			}
			File file = new File(Persistence.SAVE_FOLDER, Persistence.SAVE_SLOT_AUTO);
			try (FileWriter writer = new FileWriter(file))
			{
				writer.write(matchJson);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

}
