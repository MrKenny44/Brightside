package org.model.board.stats;

import org.model.board.Coordinate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.model.board.stats.StatisticIndex.*;

public class TurnStatistics
{
	Map<String, Integer> movesPlayed;
	/// Im Prinzip, wie viele Karten wurden ausgespielt.
	int expectedNumberOfMovesPlayed;
	List<String> moveSequence; /// Reihenfolge der Spielzüge pro Zug
	int handSize; /// Anzahlen der Karten auf der Hand des Spielers

	List<Coordinate> positions; /// Position nach jeder Karte
	Coordinate expectedPositionAfterTurn; /// Erwartete Endposition nach einem Spielzug

	int[] singleStatBuffer;

	List<Integer> hitSequence; /// Reihenfolge der getroffenen Spieler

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

	// active interactions
	int hitsOnShips = 0;      		/// Spieler trifft direkt Gegner per Broadside, Ram, Hook
	int activeMineOnShip = 0; 		/// Spieler wirft Minen und trifft direkt Schiffe
	int activeMineOnRock = 0; 		/// Spieler wirft Minen und trifft direkt Felsen
	int activeMineOnMine = 0; 		/// Spieler wirft Minen und trifft direkt Minen
	int activeMineCollisions = 0;	/// Spieler fährt in Mine aktiv rein
	int activeRockCollisions = 0;	/// Spieler fährt in Felsen aktiv rein

	// passive interactions -> global
	int targetedByShips = 0;    	/// Spieler wird getroffen von Broadside, Ram, Hook
	int passiveMineCollisions = 0;	/// Spieler wird ohne eigene Aktion von Mine getroffen
	int passiveRockCollisions = 0;	/// Spieler wird ohne eigene Aktion von Felsen getroffen
	int passiveMineOnShip = 0; 	 	/// Spieler trifft indirekt Gegner per Mine (drift, gegner turn)
	int passiveMineOnRock = 0;		/// Minen Drift zerstört Felsen
	int passiveMineOnMine = 0;		/// Minen Drift zerstört Mine

	/// Platzierung des Spielers
	int placeAtEndOfTurn;    /// gesammelte Platzierungen des Spielers am Ende des Zuges
	int placeAtEndOfTurnInActives;   /// gesammelte Platzierungen des Spielers am
	/// Ende des Zuges relativ zu allen aktiven Spielern

	int score;  /// Evaluierter Score von Computerzügen
	int processingTime; /// Wenn Bot, Dauer der Berechnung von Moves

	int turnsPlayed = 0;        /// abgeschlossene Spielzüge bis Spielgewinn
	int inactiveTurn = 0;      /// Spielzüge, in denen kein Move erfolgte
	int leadingTurns = 0;       /// Spielzüge, in denen der Spieler führt
	int place = 0;






	public TurnStatistics()
	{
		singleStatBuffer = new int[StatisticIndex.values().length];
		movesPlayed = new HashMap<>();
		moveSequence = new ArrayList<>();
		positions = new ArrayList<>();
		hitSequence = new ArrayList<>();
	}


	public Map<String, Integer> movesPlayed()
	{
		return movesPlayed;
	}

	public List<String> moveSequence()
	{
		return moveSequence;
	}

	public List<Integer> hitSequence()
	{
		return hitSequence;
	}

	public int handSize()
	{
		return singleStatBuffer[HAND_SIZE.ordinal()];
	}

	public List<Coordinate> positions()
	{
		return positions;
	}

	public Coordinate expectedPositionAfterTurn()
	{
		return expectedPositionAfterTurn;
	}

	public int riskLevel()
	{
		return singleStatBuffer[RISK_LEVEL.ordinal()];
	}

	public int pathWalked()
	{
		return singleStatBuffer[PATH_WALKED.ordinal()];
	}

	public int forwardMovements()
	{
		return singleStatBuffer[FWD_MOVEMENTS.ordinal()];
	}

	public int backwardsMovements()
	{
		return singleStatBuffer[BWD_MOVEMENTS.ordinal()];
	}

	public int sidewaysMovements()
	{
		return singleStatBuffer[SWD_MOVEMENTS.ordinal()];
	}

	public int hitsOnShips()
	{
		return singleStatBuffer[HITS_ON_SHIPS.ordinal()];
	}

	public int activeMineOnShip()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_SHIPS.ordinal()];
	}

	public int activeMineOnRock()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_ROCKS.ordinal()];
	}

	public int activeMineOnMine()
	{
		return singleStatBuffer[ACTIVE_MINES_ON_MINES.ordinal()];
	}

	public int placeAtEndOfTurn()
	{
		return singleStatBuffer[PLACE_AT_END_OF_TURN.ordinal()];
	}

	public int placeAtEndOfTurnInActives()
	{
		return singleStatBuffer[PLACE_AT_END_OF_TURN_IN_ACTIVES.ordinal()];
	}

	public int score()
	{
		return singleStatBuffer[SCORE.ordinal()];
	}

	public int processingTime()
	{
		return singleStatBuffer[PROCESSING_TIME.ordinal()];
	}

	public int targetedByShips()
	{
		return singleStatBuffer[TARGETED_BY_SHIPS.ordinal()];
	}

	public int turnsPlayed()
	{
		return singleStatBuffer[TURNS_PLAYED.ordinal()];
	}

	public int inactiveTurn()
	{
		return singleStatBuffer[INACTIVE_TURNS.ordinal()];
	}

	public int leadingTurns()
	{
		return singleStatBuffer[LEADING_TURNS.ordinal()];
	}

	public int place()
	{
		return singleStatBuffer[PLACE.ordinal()];
	}

	public int expectedNumberOfMovesPlayed()
	{
		return singleStatBuffer[EXPECTED_NUM_MOVES_PLAYED.ordinal()];
	}


}
