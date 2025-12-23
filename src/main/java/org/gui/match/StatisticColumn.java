package org.gui.match;

public enum StatisticColumn
{
	/*PLACE("Platz"),
	NAME("Name"),
	TURNS("Anzahl Züge"),
	CARDS("Gespielte Karten"),
	HITS("Getroffene Schiffe"),
	TARGET("Ziel von Schiffen"),
	ROCKS("Zerstörte Felsen"),
	MINES("Zerstörte Minen"),
	COLLISIONS("Getroffene Hindernisse"),
	PATH_WALKED("Zurückgelegte Strecke")
	;*/

	// Oben drüber in welcher Runde man ist
	PLACE("Platz"),
	NAME("Name"),
	PATH_WALKED("Zurückgelegte Strecke"),
	CARDS("Gespielte Karten"),
	HITS_ON_SHIP("Getroffene Schiffe"),
	TARGETED_BY_SHIPS("Ziel von Schiffen"),
	DESTROYED_OBSTRUCTS("Zerstörte Hindernisse"),
	COLLIDED_OBSTRUCTS("Kollidierte Hindernisse"),
	INACTIVE_TURNS("Inaktive Züge"),
	LEADING_ROUNDS("Runden als Erster beendet"),
	AVG_PLACE("Durchschnittliche Platzierung")
	;

	private final String title;

	StatisticColumn(String title)
	{
		this.title = title;
	}

	String title()
	{
		return title;
	}

	static String[] allTitles()
	{
		String[] columns = new String[values().length];
		for(StatisticColumn c : StatisticColumn.values())
		{
			columns[c.ordinal()] = c.title();
		}
		return columns;
	}

}
