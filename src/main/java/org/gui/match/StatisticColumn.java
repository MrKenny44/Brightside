package org.gui.match;

public enum StatisticColumn
{
	PLACE("Platz"),
	NAME("Name"),
	ID("ID"),
	TURNS("Anzahl Züge"),
	TARGET("Ziel von Schiffen"),
	HITS("Getroffene Schiffe"),
	ROCKS("Zerstörte Felsen"),
	MINES("Zerstörte Minen"),
	CARDS("Gespielte Karten")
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
