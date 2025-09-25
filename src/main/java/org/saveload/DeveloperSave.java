package org.saveload;

import org.model.match.Match;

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
