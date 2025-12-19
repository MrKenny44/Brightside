package org.model.board.stats;

public enum StatisticIndex
{
	EXPECTED_NUM_MOVES_PLAYED, 	// Erwartete Anzahl an gespielten Moves eines Bots
	HAND_SIZE, 					// Anzahlen der Karten auf der Hand des Spielers
	RISK_LEVEL, 				// Risiko des Spielzugs anhand der Endposition
	FWD_MOVEMENTS,				// Wie viele Felder ist der Spieler nach vorne gekommen.
								// Per: Forward, Steer, Hook, Ram, Maneuver
	BWD_MOVEMENTS,				// Wie viele Felder wurde der Spieler nach hinten geworfen.
								// Per: Rock, Mine, Ram, Hook, Broadside, Maneuver, LayMines
	SWD_MOVEMENTS,   			// Wie viele Felder ist der Spieler zur Seite gegangen.
								// Per: Ram, Maneuver, Steer, BroadSide
	PATH_WALKED,				// Summe von Bewegungen in jeglicher Richtung
	HITS_ON_SHIPS,
	ACTIVE_MINES_ON_SHIPS,
	ACTIVE_MINES_ON_ROCKS,
	ACTIVE_MINES_ON_MINES,
	ACTIVE_MINE_COLLISIONS,
	ACTIVE_ROCK_COLLISIONS,
	TARGETED_BY_SHIPS,
	PASSIVE_MINE_COLLISIONS,
	PASSIVE_ROCK_COLLISIONS,
	PASSIVE_MINE_ON_SHIP,
	PASSIVE_MINE_ON_ROCK,
	PASSIVE_MINE_ON_MINE,
	PLACE_AT_END_OF_TURN,
	PLACE_AT_END_OF_TURN_IN_ACTIVES,
	SCORE,
	PROCESSING_TIME,
	TURNS_PLAYED,
	INACTIVE_TURNS,
	LEADING_TURNS,
	PLACE;
}
