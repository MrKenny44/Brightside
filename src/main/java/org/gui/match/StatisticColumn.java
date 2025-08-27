package org.gui.match;

public enum StatisticColumn
{
	PLACE("Platz"),
	NAME("Name"),
	TURNS("Anzahl Züge"),
	CARDS("Gespielte Karten"),
	HITS("Getroffene Schiffe"),
	TARGET("Ziel von Schiffen"),
	ROCKS("Zerstörte Felsen"),
	MINES("Zerstörte Minen"),
	COLLISIONS("Getroffene Hindernisse"),
	PATH_WALKED("Zurückgelegte Strecke")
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
