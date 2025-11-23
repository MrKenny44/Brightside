package org.model.board.stats;

import org.model.board.Coordinate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TurnStatistic
{
	Map<String, Integer> movesPlayed;
	/// Im Prinzip, wie viele Karten wurden ausgespielt.
	int expectedNumberOfMovesPlayed;
	List<String> moveSequence; /// Reihenfolge der Spielzüge pro Zug
	int handSize; /// Anzahlen der Karten auf der Hand des Spielers

	List<Coordinate> positions; /// Position nach jeder Karte
	Coordinate expectedPositionAfterTurn; /// Erwartete Endposition nach einem Spielzug

		/* per evaluatePosition
		1: wenig risiko
		2: mittleres Risiko
		3: hohes Risiko
		 */
	int riskLevel; /// Risiko des Spielzugs anhand der Endposition

	int pathWalked = 0;         /// Summe von Bewegungen in jeglicher Richtung

	int forwardMovements = 0;   /// Wie viele Felder ist der Spieler nach vorne gekommen.
	/// Per: Forward, Steer, Hook, Ram, Maneuver

	int backwardsMovements = 0; /// Wie viele Felder wurde der Spieler nach hinten geworfen.
	/// Per: Rock, Mine, Ram, Hook, Broadside, Maneuver, LayMines

	int sidewaysMovements = 0;  /// Wie viele Felder ist der Spieler zur Seite gesprungen.
	/// Per: Ram, Maneuver, Steer, BroadSide

		/*
		Beachte: Es werden keine Aussagen über die Auswirkungen der korrespondierenden Züge gemacht.
					 (z.B. Anzahl der Felder, die ein Schiff tatsächlich zurückgeworfen wird)
		*/
	int hitsOnShips = 0;        /// Spieler trifft Gegner per  Broadside, Ram, Hook

	int activeMineOnShip = 0; /// Spieler wirft Minen und trifft direkt Schiff
	int activeMineOnRock = 0; /// Spieler wirft Minen und trifft direkt Felsen
	int activeMineOnMine = 0; /// Spieler wirft Minen und trifft direkt Minen

	/// Platzierung des Spielers
	int placeAtEndOfTurn;    /// gesammelte Platzierungen des Spielers am Ende des Zuges
	int placeAtEndOfTurnInActives;   /// gesammelte Platzierungen des Spielers am
	/// Ende des Zuges relativ zu allen aktiven Spielern

	int score;  /// Evaluierter Score von Computerzügen
	Long processingTime; /// Wenn Bot, Dauer der Berechnung von Moves

	/*
		Globale variablen Zug unabhängig hochgezählt -> mov in Playerstatistics
	 */
	int targetedByShips = 0;    /// Spieler wird getroffen von Broadside, Ram, Hook
	int damageMines = 0;        /// Spieler trifft Schiff per Mine (direkt/indirekt)
	int mineCollisions = 0;     /// Spieler wurde durch Mine getroffen (direkt, indirekt, drift)
	int rockCollisions = 0;     /// Spieler wurde durch Rock getroffen
	int turnsPlayed = 0;        /// abgeschlossene Spielzüge bis Spielgewinn
	int inactiveTurns = 0;      /// Spielzüge, in denen kein Move erfolgte
	int leadingTurns = 0;       /// Spielzüge, in denen der Spieler führt
	int place = 0;
	int clearMines = 0;

	/// Spieler entfernt Hindernis (außer Schiff) per Mine
	int destroyedMines = 0;     /// Spieler entfernt Mine per Mine
	int destroyedRocks = 0;     /// Spieler entfernt Rock per Mine

	public TurnStatistic()
	{
		movesPlayed = new HashMap<>();
		moveSequence = new ArrayList<>();
		positions = new ArrayList<>();
	}

	public void print()
	{

	}

	public Map<String, Integer> getMovesPlayed()
	{
		return movesPlayed;
	}

	public List<String> getMoveSequence()
	{
		return moveSequence;
	}

	public int getHandSize()
	{
		return handSize;
	}

	public List<Coordinate> getPositions()
	{
		return positions;
	}

	public Coordinate getExpectedPositionAfterTurn()
	{
		return expectedPositionAfterTurn;
	}

	public int getRiskLevel()
	{
		return riskLevel;
	}

	public int getPathWalked()
	{
		return pathWalked;
	}

	public int getForwardMovements()
	{
		return forwardMovements;
	}

	public int getBackwardsMovements()
	{
		return backwardsMovements;
	}

	public int getSidewaysMovements()
	{
		return sidewaysMovements;
	}

	public int getHitsOnShips()
	{
		return hitsOnShips;
	}

	public int getActiveMineOnShip()
	{
		return activeMineOnShip;
	}

	public int getActiveMineOnRock()
	{
		return activeMineOnRock;
	}

	public int getActiveMineOnMine()
	{
		return activeMineOnMine;
	}

	public int getPlaceAtEndOfTurn()
	{
		return placeAtEndOfTurn;
	}

	public int getPlaceAtEndOfTurnInActives()
	{
		return placeAtEndOfTurnInActives;
	}

	public int getScore()
	{
		return score;
	}

	public Long getProcessingTime()
	{
		return processingTime;
	}

	public int getTargetedByShips()
	{
		return targetedByShips;
	}

	public int getDamageMines()
	{
		return damageMines;
	}

	public int getMineCollisions()
	{
		return mineCollisions;
	}

	public int getRockCollisions()
	{
		return rockCollisions;
	}

	public int getTurnsPlayed()
	{
		return turnsPlayed;
	}

	public int getInactiveTurns()
	{
		return inactiveTurns;
	}

	public int getLeadingTurns()
	{
		return leadingTurns;
	}

	public int getPlace()
	{
		return place;
	}

	public int getClearMines()
	{
		return clearMines;
	}

	public int getDestroyedMines()
	{
		return destroyedMines;
	}

	public int getDestroyedRocks()
	{
		return destroyedRocks;
	}

	public int getExpectedNumberOfMovesPlayed()
	{
		return expectedNumberOfMovesPlayed;
	}

}
