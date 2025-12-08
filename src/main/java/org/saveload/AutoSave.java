package org.saveload;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.de_serialization.DeSerializer;
import org.model.match.Match;

import java.io.*;

/**
* <p>Repräsentiert den automatischen Speicherstand, der am Anfang jedes Spielzuges entsteht.</p>
*
* <p>Diese Klasse ist Teil des <strong>Dependency Injection</strong> Patterns. Siehe hierzu die
* Dokumentation zu {@link Persistence} und {@link org.controller.MatchController}.</p>
*/
public class AutoSave implements Persistence
{
	/**
	 * Dateikennung der json Datei der automatischen Speicherung.
	 */
	public static final String SAVE_SLOT_AUTO = "autosave.json";
	private final DeSerializer deSerializer = new DeSerializer();

	@Override
	public boolean save(Match match)
	{
		String matchJson = deSerializer.serializeAndIncludeHash(match, Match.class);
		try
		{
			File directory = new File(SaveSlot.SAVE_FOLDER);
			if (!directory.exists() && !directory.mkdirs())
			{
				throw new FileNotFoundException(
					"Could not create folder: " + SaveSlot.SAVE_FOLDER);
			}
			File file = new File(SaveSlot.SAVE_FOLDER, SAVE_SLOT_AUTO);
			try (FileWriter writer = new FileWriter(file))
			{
				writer.write(matchJson);
				return true;
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Override
	public Match load()
	{
		File autoSaveFile = new File(SaveSlot.SAVE_FOLDER, SAVE_SLOT_AUTO);

		try(var fileReader = new FileReader(autoSaveFile))
		{
			return deSerializer.deserialize(fileReader, Match.class);
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	@Override
	public boolean delete()
	{
		return false;
	}

	@Override
	public boolean exists()
	{
		return new File(SaveSlot.SAVE_FOLDER, SAVE_SLOT_AUTO).exists();
	}
}
