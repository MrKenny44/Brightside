package org.saveload;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.de_serialization.DeSerializer;
import org.de_serialization.SaveFileValidator;
import org.model.match.Match;

import java.io.*;

/**
* <p>Repräsentiert ein in einer beliebigen Datei abgelegten Speicherstand.</p>
*
* <p>Diese Klasse ist Teil des <strong>Dependency Injection Patterns</strong>. Siehe hierzu die
* Dokumentation zu {@link Persistence} und {@link org.controller.MatchController}.</p>
*/
public class CustomSaveFile implements Persistence
{
	private final File saveFile;
	private final DeSerializer deSerializer = new DeSerializer();
	private final AutoSave autoSave = new AutoSave();

	public CustomSaveFile(File saveFile)
	{
		this.saveFile = saveFile;
	}

	public CustomSaveFile(String fullPath)
	{
		fullPath = fullPath.toLowerCase().endsWith(".json")
			? fullPath
			: fullPath + ".json";

		this.saveFile = new File(fullPath);
	}

	/**
	 * Sichert JSON-Format eines Matches in eine externe Datei.
	 *
	 * @param match Match, das gesichert werden soll.
	 * @return true, wenn das Match erfolgreich gespeichert wurde.
	 */
	@Override
	public boolean save(Match match)
	{
		if(match.isOver())
		{
			System.err.println("Match is not running. Cannot save finished match.");
			return false;
		}

		try(FileWriter writer = new FileWriter(saveFile))
		{
			writer.write(deSerializer.serializeAndIncludeHash(autoSave.load(), Match.class));
			return true;
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	/**
	 * Lädt Match aus einer Speicherdatei.
	 *
	 * @return Match, konvertiert aus JSON-Format.
	 */
	@Override
	public Match load()
	{
		Match match;
		try
		{
			SaveFileValidator validator = new SaveFileValidator();
			if(!validator.validate(saveFile))
			{
				throw new RuntimeException("file might be corrupted");
			}

			try (JsonReader reader = new JsonReader(new FileReader(saveFile)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				match = deSerializer.deserialize(jsonElement, Match.class);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}

		return match;
	}

	@Override
	public boolean delete()
	{
		try
		{
			if (!saveFile.exists())
			{
				throw new FileNotFoundException();
			}

			return saveFile.delete();
		}
		catch (IOException _)
		{
			return false;
		}
	}

	@Override
	public boolean exists()
	{
		return saveFile.exists();
	}
}
