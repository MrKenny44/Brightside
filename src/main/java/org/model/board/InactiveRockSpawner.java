package org.model.board;

/**
 * Diese Klasse ist Teil des <strong>Strategy Patterns</strong>: Sie repräsentiert eine konkrete Strategie,
 * ein Feld zum Respawnen eines Felsens auszuwählen.
 * Mit dieser Strategie wird zu Testzwecken kein Felsen gespawnt.
 */
public class InactiveRockSpawner implements RockSpawner
{
	/**
	 * <p>Tut nichts. Das übergebene Spielbrett wird unverändert zurückgegeben.</p>
	 *
	 * <p>Diese Methode ist Teil des <strong>Strategy Patterns</strong>: Unterschiedliche Klassen des Interfaces
	 * {@link RockSpawner} wählen die neue Position des Felsens unterschiedlich aus.</p>
	 *
	 * @param board Das Spielbrett, auf dem ein Felsen abzulegen wäre
	 * @return Das unveränderte Spielbrett
	 */
	@Override
	public Board spawnRock(Board board)
	{
		return board;
	}

	/**
	 * <p>Tut nichts. Das übergebene Spielbrett wird unverändert zurückgegeben.</p>
	 *
	 * <p>Diese Methode ist Teil des <strong>Strategy Patterns</strong>: Unterschiedliche Klassen des Interfaces
	 * {@link RockSpawner} wählen die neue Position des Felsens unterschiedlich aus.</p>
	 *
	 * @param board Das Spielbrett, auf dem ein Felsen abzulegen wäre
	 * @return Das unveränderte Spielbrett
	 */
	@Override
	public Board prepareRocks(Board board)
	{
		return board;
	}
}
