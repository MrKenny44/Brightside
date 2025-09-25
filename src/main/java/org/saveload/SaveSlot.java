package org.saveload;

import org.de_serialization.DeSerializer;
import org.model.match.Match;

import java.io.*;
import java.util.Optional;

public class SaveSlot implements Persistence
{
	/**
	 * Ort, an denen sich die mit den Save-Slots verbundenen Speicherdateien befinden.
	 */
	public static final String SAVE_FOLDER = "src/savefiles";

	private final int slotNumber;
	private static final int MAX_SLOT = 5;
	private final CustomSaveFile saveFile;

	private SaveSlot(int slotNumber)
	{
		this.slotNumber = slotNumber;
		var fileName = "%s/saveSlot%s.json".formatted(SAVE_FOLDER, slotNumber);
		saveFile = new CustomSaveFile(fileName);
	}

	@Deprecated
	public SaveSlot(String slot)
	{
		saveFile = new CustomSaveFile(slot);
		slotNumber = 0;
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

	/**
	 * Sichert JSON-Format eines Matches in einen Speicherslot.
	 *
	 * @param match Match Zustand, der gesichert werden soll.
	 * @return true, wenn Match erfolgreich gespeichert wurde.
	 */
	@Override
	public boolean save(Match match)
	{
		return saveFile.save(match);
	}

	/**
	 * Lädt Match aus einem Speicherslot.
	 *
	 * @return Match, konvertiert aus JSON Format.
	 */
	@Override
	public Match load()
	{
		return saveFile.load();
	}

	/**
	 * Löscht den Inhalt eines Speicherslots.
	 *
	 * @return true, wenn Speicherinhalt erfolgreich gelöscht wurde.
	 */
	@Override
	public boolean delete()
	{
		return saveFile.delete();
	}

	@Override
	public boolean exists()
	{
		return saveFile.exists();
	}
}
