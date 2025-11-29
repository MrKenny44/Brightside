package org.online;

import org.memento.Caretaker;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.IncompleteMove;
import org.model.moves.Move;
import org.model.player.Player;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;

import java.util.List;
import java.util.Optional;

public interface MatchProxy extends AutoCloseable
{
	void endTurn() throws FaultyConnection;

	void saveState(Caretaker matchCaretaker);

	void restoreState(Caretaker matchCaretaker);

	boolean save(Persistence save);

	Player currentPlayer();

	Coordinate currentPlayerPosition();

	int currentTurn();

	Board board();

	String transcribe();

	int numberMoves();

	int numberRounds();

	int positionInStartingOrder(int id);

	int positionInStartingOrder(Player player);

	List<Player> startingPlayerOrder();

	List<Integer> activePlayers();

	List<Integer> activePlayerIDs();

	int totalPlayerCount();

	List<Player> winners();

	List<Card> startingLoadout();

	boolean isOver();

	BoardStatistics boardStatistics();

	void currentPlayerPlayCard(Card playedCard, Coordinate[] targets) throws FaultyConnection;

	void executeCheatMove(Card card, Move move);

	List<IncompleteMove> selectBotMoves();

	Optional<Ship> shipAtCoordinate(Coordinate coordinate);

	int currentPlayerHandSize();

	int maxLane();

	int maxProgress();

	void placeEntity(Coordinate position, Entity entity);

	boolean currentPlayerHasWon();

	void refreshRemote() throws FaultyConnection;

	boolean hasTurn();

	@Override
	void close() throws FaultyConnection;
}
