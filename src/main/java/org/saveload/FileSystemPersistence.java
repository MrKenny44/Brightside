package org.saveload;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.de_serialization.DeSerializer;
import org.de_serialization.SaveFileValidator;
import org.model.match.Match;
import org.util.UnderConstruction;

import java.io.*;

public class FileSystemPersistence implements Persistence
{
	private final DeSerializer deSerializer = new DeSerializer();

	@Override
	public boolean saveSlot(SaveSlot slot, Match match)
	{
		throw new UnderConstruction();
	}

	/**
	 * Sichert JSON-Format eines Matches in einen Speicherslot.
	 *
	 * @param slot ausgewählter Speicherslot
	 * @param match Match Zustand, der gesichert werden soll.
	 * @return true, wenn Match erfolgreich gespeichert wurde.
	 */
	@Override
	public boolean saveSlot(String slot, Match match)
	{
		if(match.isOver())
		{
			return false;
		}

		try
		{
			File directory = new File(Persistence.SAVE_FOLDER);
			if (!directory.exists() && !directory.mkdirs())
			{
				throw new FileNotFoundException(
					"Could not create folder: " + Persistence.SAVE_FOLDER);
			}

			File file = new File(Persistence.SAVE_FOLDER, slot);
			try (FileWriter writer = new FileWriter(file))
			{
				writer.write(loadAutoSaveJson());
				return true;
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	/**
	 * Lädt Match aus einem Speicherslot.
	 *
	 * @param slot ausgewählter Speicherslot.
	 * @return Match, konvertiert aus JSON Format.
	 */
	@Override
	public Match loadSlot(String slot)
	{
		Match match;
		try
		{
			File file = new File(SAVE_FOLDER, slot);

			SaveFileValidator validator = new SaveFileValidator();
			if(!validator.validate(file))
			{
				throw new RuntimeException("save slot might be corrupted");
			}

			try (JsonReader reader = new JsonReader(new FileReader(file)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				match = deSerializer.deserialize(jsonElement);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}

		return match;
	}

	/**
	 * Löscht den Inhalt eines Speicherslots.
	 *
	 * @param identifier ausgewählter Speicherslot.
	 * @return true, wenn Speicherinhalt erfolgreich gelöscht wurde.
	 */
	@Override
	public boolean deleteSlot(String identifier)
	{
		try
		{
			File directory = new File(SAVE_FOLDER);
			if (!directory.exists())
			{
				throw new FileNotFoundException();
			}

			File file = new File(SAVE_FOLDER, identifier);
			return file.delete();

		}
		catch (IOException e)
		{
			return false;
		}
	}

	/**
	 * Sichert JSON-Format eines Matches in eine externe Datei.
	 *
	 * @param path Absoluter Pfad, an dem die Datei gespeichert werden soll.
	 * @param match Match, das gesichert werden soll.
	 * @return true, wenn das Match erfolgreich gespeichert wurde.
	 */
	@Override
	public boolean saveFile(String path, Match match)
	{
		if(match.isOver())
		{
			System.err.println("Match is not running. Cant save finished match.");
			return false;
		}
		if (!path.toLowerCase().endsWith(".json"))
		{
			path += ".json";
		}

		File file = new File(path);
		try (FileWriter writer = new FileWriter(file))
		{
			writer.write(loadAutoSaveJson());
			return true;
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	/**
	 * Lädt Match aus einer Speicherdatei.
	 *
	 * @param path Absoluter Pfad der Datei.
	 * @return Match, konvertiert aus JSON-Format.
	 */
	@Override
	public Match loadFile(String path)
	{
		Match match;
		try
		{
			File file = new File(path);
			SaveFileValidator validator = new SaveFileValidator();
			if(!validator.validate(file))
			{
				throw new RuntimeException("file might be corrupted");
			}

			try (JsonReader reader = new JsonReader(new FileReader(file)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				match = deSerializer.deserialize(jsonElement);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}

		return match;
	}

	@Override
	public boolean deleteFile(String identifier)
	{
		throw new UnderConstruction();
	}

	String loadAutoSaveJson()
	{
		try
		{
			File autoSave = new File(Persistence.SAVE_FOLDER, Persistence.SAVE_SLOT_AUTO);
			if(!autoSave.exists())
			{
				throw new FileNotFoundException("Auto save file not found.");
			}

			File directory = new File(Persistence.SAVE_FOLDER);
			if (!directory.exists())
			{
				throw new IOException("directory does not exist.");
			}

			try (JsonReader reader = new JsonReader(new FileReader(autoSave)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				Match matchAuto = deSerializer.deserialize(jsonElement);
				return deSerializer.serialize(matchAuto);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}




}
