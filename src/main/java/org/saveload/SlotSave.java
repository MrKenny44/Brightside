package org.saveload;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.controller.MatchController;
import org.model.match.Match;

import java.io.*;

/**
 * <p>SlotSave wird zum Speichern und Laden von Spielständen auf den gegebenen Speicherslots
 * verwendet.</p>
 *
 * <p>Diese Klasse ist Teil des <strong>Dependency Injection Entwurfsmusters</strong>:
 * Implementierung des {@link Persistence}-Interfaces; wird als Parameter in Speicher- und
 * Lade-Methoden vom {@link MatchController} injiziert.</p>
 */
public class SlotSave implements Persistence
{

	/**
	 * Dateikennung der json Datei der automatischen Speicherung.
	 */
	public static final String SAVE_SLOT_AUTO = "autosave.json";
	/**
	 * Dateikennung für json Datei der Speicherung für Entwicklungszwecke.
	 */
	public static final String SAVE_SLOT_DEV = "saveSlotDev.json";
	/**
	 * Ort, an denen sich die mit den Save-Slots verbundenen Speicherdateien befinden.
	 */
	public static final String SAVE_FOLDER = "src/savefiles";

	private final Gson gson;

	public SlotSave()
	{
		gson = getGson();
	}

	/**
	 * Umwandlung von Match in Json
	 * @param match - soll serialisiert werden
	 * @return Json String vom Match
	 */
	public String serialize(Match match)
	{
		String json = gson.toJson(match, Match.class);
		JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
		SHA256 sha256 = new SHA256();
		jsonObject.addProperty("hash", sha256.encodeText(json));
		return gson.toJson(jsonObject);
	}

	/**
	 * Umwandlung von Json zu Match
	 * @param jsonElement Match Json
	 * @return Match Objekt
	 */
	public Match deserialize(JsonElement jsonElement)
	{
		return gson.fromJson(jsonElement, Match.class);
	}


	/**
	 * Sichert JSON-Format eines Matches in einen Speicherslot.
	 * @param slot ausgewählter Speicherslot
	 * @param match Match Zustand, der gesichert werden soll.
	 * @return true, wenn Match erfolgreich gespeichert wurde.
	 */
	@Override
	public boolean save(String slot, Match match)
	{
		if(!match.isRunning())
		{
			return false;
		}

		try
		{
			File directory = new File(SlotSave.SAVE_FOLDER);
			if (!directory.exists() && !directory.mkdirs())
			{
				throw new FileNotFoundException("Could not create folder: " + SlotSave.SAVE_FOLDER);
			}

			File file = new File(SlotSave.SAVE_FOLDER, slot);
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
	 * @param slot ausgewählter Speicherslot.
	 * @return Match, konvertiert aus JSON Format.
	 */
	@Override
	public Match load(String slot)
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
				match = deserialize(jsonElement);
				MatchValidator matchValidator = new MatchValidator();
				if(!matchValidator.validate(match))
				{
					throw new RuntimeException("save slot might be corrupted");
				}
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
	 * @param slot ausgewählter Speicherslot.
	 * @return true, wenn Speicherinhalt erfolgreich gelöscht wurde.
	 */
	public boolean delete(String slot)
	{
		try
		{
			File directory = new File(SAVE_FOLDER);
			if (!directory.exists())
			{
				throw new FileNotFoundException();
			}

			File file = new File(SAVE_FOLDER, slot);
			return file.delete();

		}
		catch (IOException e)
		{
			return false;
		}
	}

	String loadAutoSaveJson()
	{
		try
		{
			File autoSave = new File(SlotSave.SAVE_FOLDER, SlotSave.SAVE_SLOT_AUTO);
			if(!autoSave.exists())
			{
				throw new FileNotFoundException("Auto save file not found.");
			}

			File directory = new File(SlotSave.SAVE_FOLDER);
			if (!directory.exists())
			{
				throw new IOException("directory does not exist.");
			}

			try (JsonReader reader = new JsonReader(new FileReader(autoSave)))
			{
				JsonElement jsonElement = JsonParser.parseReader(reader);
				Match matchAuto = deserialize(jsonElement);
				return serialize(matchAuto);
			}
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

}
