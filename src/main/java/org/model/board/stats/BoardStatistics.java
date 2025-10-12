package org.model.board.stats;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.moves.Move;
import org.model.player.Player;

import java.util.List;
import java.util.Map;

public interface BoardStatistics
{
	void incrementMovePlayed(Move move, int playerID);


	public void incrementTurnsPlayed(int playerID);


	public void recordInactiveTurn(int playerID);


	public void incrementHitsOnShips(int playerID);


	public void incrementShipCollisions(int playerID);


	public void incrementPathMoved(int playerID, Coordinate origin, Coordinate destination);


	public void incrementMineStats(int targetID, int placerID);


	public void incrementClearMines(int playerID, boolean isMine);


	public void incrementMineCollisions(int playerID);



	public void incrementRockCollisions(int playerID);



	public void setPlace(int playerID);


	public void setRoundsPlayed(int roundsPlayed);


	public void collectProcessingTime(int playerID, long time);


	public void collectPlaceAtEndOfTurn(int playerID, Board board);


	default int findCurrentPlaceOfPlayer(int playerID, Board board, int winnersCount,
										 boolean inActives)
	{
		int playerProgress;
		try
		{
			playerProgress = board.findShip(playerID).e1().progress();
		}
		catch(Exception e)
		{
			return inActives ? 1 : playerStats().get(playerID).place;
		}
		return 1 + winnersCount + (int) board.boardLayout().keySet()
			.stream()
			.filter(coordinate -> board.boardLayout().get(coordinate).isShip())
			.filter(coordinate -> coordinate.progress() > playerProgress)
			.count();
	}

	Map<Integer, PlayerStatistics> playerStats();

	List<Player> players();

	void setPlayers(List<Player> players);

	default String findPlayerName(int playerID)
	{
		return players().stream()
			.filter(p -> p.getPlayerID() == playerID)
			.map(Player::name)
			.findFirst()
			.orElseThrow(() -> new IllegalArgumentException("Invalid playerID: " + playerID));
	}


}
