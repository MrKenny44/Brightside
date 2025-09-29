package org.saveload;

import org.model.match.Match;

/**
* <p>Repräsentiert einen Speicherstand, der für Entwicklungszwecke oder bei Tests der Persistenz
* angelegt wird.</p>
*
* <p>Diese Klasse ist Teil des <strong>Dependency Injection</strong> Patterns. Siehe hierzu die
* Dokumentation zu {@link Persistence} und {@link org.controller.MatchController}.</p>
*/
public class DeveloperSave implements Persistence
{
	/**
	 * Dateikennung für json Datei der Speicherung für Entwicklungszwecke.
	 */
	public static final String SAVE_SLOT_DEV = "saveSlotDev.json";
	private final Persistence devFile= new CustomSaveFile(SAVE_SLOT_DEV);

	@Override
	public boolean save(Match match)
	{
		return devFile.save(match);
	}

	@Override
	public Match load()
	{
		return devFile.load();
	}

	@Override
	public boolean delete()
	{
		return devFile.delete();
	}

	@Override
	public boolean exists()
	{
		return devFile.delete();
	}
}
