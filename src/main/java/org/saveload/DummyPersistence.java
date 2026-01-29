package org.saveload;

import org.model.match.Match;

/**
* <p>Repräsentiert einen Speicherstand, der für Testzwecke eingesetzt werden kann, die nicht die
* Persistenz testen und auch nicht von ihr abhängen sollen. Diese Klasse speichert keine
* Spielstände. Zu versuchen, einen Spielstand zu laden, wird immer mit einer Exception
* fehlschlagen.</p>
*
* <p>Diese Klasse ist Teil des <strong>Dependency Injection Patterns</strong>. Siehe hierzu die
* Dokumentation zu {@link Persistence} und {@link org.controller.MatchController}.</p>
*/
public class DummyPersistence implements Persistence
{

	@Override
	public boolean save(Match match)
	{
		return true;
	}

	@Override
	public Match load()
	{
		throw new UnsupportedOperationException();
	}

	@Override
	public boolean delete()
	{
		return true;
	}

	@Override
	public boolean exists()
	{
		return true;
	}
}
