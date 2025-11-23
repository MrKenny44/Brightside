package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.player.Player;

import java.util.List;

public interface BoardStatisticsOld
{
	void incrementMovePlayed(Move move, int playerID);


	void incrementTurnsPlayed(int playerID);


	void recordInactiveTurn(int playerID);


	void incrementHitsOnShips(int playerID);


	void incrementShipCollisions(int playerID);


	void incrementPathMoved(int playerID, Coordinate origin, Coordinate destination);


	void incrementMineStats(int targetID, int placerID);


	void incrementClearMines(int playerID, boolean isMine);


	void incrementMineCollisions(int playerID);



	void incrementRockCollisions(int playerID);


	void setPlace(int playerID);


	void setRoundsPlayed(int roundsPlayed);


	void collectProcessingTime(int playerID, long time);


	void collectPlaceAtEndOfTurn(int playerID, Board board, int numberOfWinners);

	PlayerStatistics playerStats(int id);

	List<Player> players();

	void initializeWithPlayers(List<Player> players);

	default String findPlayerName(int playerID)
	{
		return players().stream()
			.filter(p -> p.getPlayerID() == playerID)
			.map(Player::name)
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Invalid playerID: " + playerID));
	}

	/*

	int amountOfLeadingPositions();

	int averagePlaceInActives();

	int averagePlaceDuringMatch();

	Long q3ProcessingTime();

	Long medianProcessingTime();

	Long meanProcessingTime();

	Long sumProcessingTime();

	int cardsPlayed();

	*/

}
