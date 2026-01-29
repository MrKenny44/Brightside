package org.saveload;

import org.model.match.Match;

import java.util.Optional;

/**
* <p>Repräsentiert einen Speicherstand in einem von fünf vordefinierten Slots, d.h. Speicherdateien
* unter einem vordefinierten Pfad.</p>
*
* <p>Diese Klasse ist Teil des <strong>Dependency Injection Patterns</strong>. Siehe hierzu die
* Dokumentation zu {@link Persistence} und {@link org.controller.MatchController}.</p>
*/
public class SaveSlot implements Persistence
{
	/**
	 * Ort, an denen sich die mit den Save-Slots verbundenen Speicherdateien befinden.
	 */
	public static final String SAVE_FOLDER = "src/savefiles";

	private static final int MAX_SLOT = 5;
	private final CustomSaveFile saveFile;

	private SaveSlot(int slotNumber)
	{
		var fileName = "%s/saveSlot%s.json".formatted(SAVE_FOLDER, slotNumber);
		saveFile = new CustomSaveFile(fileName);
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
