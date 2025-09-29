package org.model.board;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns</strong>: Sie repräsentiert eine
 * konkrete Strategie, ein Feld zum Respawn eines Felsens auszuwählen. Mit dieser Strategie wird zu
 * Testzwecken kein Felsen gespawnt.</p>
 */
public class InactiveRockSpawner implements RockSpawner
{
	/**
	 * <p>Tut nichts. Das übergebene Spielbrett wird unverändert zurückgegeben.</p>
	 *
	 * <p>Diese Methode ist Teil des <strong>Strategy Patterns</strong>: Unterschiedliche Klassen
	 * des Interfaces {@link RockSpawner} wählen die neue Position des Felsens
	 * unterschiedlich aus.</p>
	 *
	 * @param board Das Spielbrett, auf dem ein Felsen abzulegen wäre
	 * @return Das unveränderte Spielbrett
	 */
	@Override
	public GameBoard spawnRock(GameBoard board)
	{
		return board;
	}

	/**
	 * <p>Tut nichts. Das übergebene Spielbrett wird unverändert zurückgegeben.</p>
	 *
	 * <p>Diese Methode ist Teil des <strong>Strategy Patterns</strong>: Unterschiedliche Klassen
	 * des Interfaces {@link RockSpawner} wählen die neue Position des Felsens
	 * unterschiedlich aus.</p>
	 *
	 * @param board Das Spielbrett, auf dem ein Felsen abzulegen wäre
	 * @return Das unveränderte Spielbrett
	 */
	@Override
	public GameBoard prepareRocks(GameBoard board)
	{
		return board;
	}
}
