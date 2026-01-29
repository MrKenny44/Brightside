package org.gui.match;

import java.util.List;

/**
* Repräsentiert eine grafische Komponente zur Darstellung einer laufenden Partie, die aktualisiert
* werden kann und wiederum ihre "Kinder" aktualisiert. Das heißt auch: Das oberste {@link Update} in
* der Baumstruktur (das {@link MatchPanel}) zu aktualisieren heißt, dass alle Komponenten den
* aktuellen Spielstand anzeigen. Diese baumförmige Delegationsweise macht dieses Interface und alle
* implementierenden Klassen zum Teil des <strong>Composite Patterns</strong>.
*/
public interface Update
{
	void updateAll();

	static void updateAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateAll();
		}
	}
}
