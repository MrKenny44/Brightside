package org.online;

import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.OngoingBoardStatistics;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.IncompleteMove;
import org.model.player.Player;

import java.util.List;
import java.util.Optional;

public interface MatchProxy
{
	void endTurn();

	Player activePlayerByID(int id);

	Coordinate currentPlayerPosition();

	int currentTurn();

	Board board();

	String transcribe();

	int numberMoves();

	int numberTurns();

	int numberRounds();

	List<Player> players();

	List<Integer> activePlayers();

	List<Card> startingLoadout();

	boolean isOver();

	Optional<BoardStatistics> boardStatistics();

	void currentPlayerPlayCard(Card playedCard, Coordinate[] targets);

	List<IncompleteMove> selectBotMoves();

	Optional<Ship> shipAtCoordinate(Coordinate coordinate);

	int currentPlayerHandSize();

	int maxLane();

	int maxProgress();

	void placeEntity(Coordinate position, Entity entity);

	boolean currentPlayerHasWon();
}
