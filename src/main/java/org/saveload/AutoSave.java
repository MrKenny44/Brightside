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
	private DeSerializer deSerializer = new DeSerializer();

	@Override
	public boolean save(Match match)
	{
		var deSerializer = new DeSerializer();
		String matchJson = deSerializer.serialize(match);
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
		return deSerializer.deserialize(loadAutoSaveJson(deSerializer), Match.class);
	}

	private String loadAutoSaveJson(DeSerializer deSerializer)
	{
		try
		{
			File autoSave = new File(SaveSlot.SAVE_FOLDER, SAVE_SLOT_AUTO);
			if(!autoSave.exists())
			{
				throw new FileNotFoundException("Auto save file not found.");
			}

			File directory = new File(SaveSlot.SAVE_FOLDER);
			if (!directory.exists())
			{
				throw new IOException("directory does not exist.");
			}

			try (JsonReader reader = new JsonReader(new FileReader(autoSave)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				Match matchAuto = deSerializer.deserialize(jsonElement, Match.class);
				return deSerializer.serialize(matchAuto);
			}
		}
		catch (IOException e)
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
		return true;
	}
}
