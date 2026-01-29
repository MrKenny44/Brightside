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

/**
* <p>Dieses Interface ist Teil des <strong>Proxy Patterns</strong>. Je nach implementierender Klasse
* liegt entweder eine lokale Partie vor (s. {@link LocalMatch}), eine online gehostete Partie
* (s. {@link HostMatch}) oder eine Teilnahme an der Partie eines Mitspielers
* (s. {@link ClientMatch}).</p>
*
* <p>Dabei verwenden sowohl das {@link HostMatch} als auch das {@link ClientMatch} intern ein
* {@link LocalMatch}: Der Host als die eigentliche Spiellogik, die um die Online-Features nur
* ergänzt wird (ein sog. Remote Proxy), der Client zusätzlich als Cache, um nicht für jeden Aufruf
* eine Anfrage übers Netzwerk senden zu müssen.</p>
*/
public interface MatchProxy extends AutoCloseable
{
	boolean isLocal();

	void endTurn() throws FaultyConnection;

	void saveState(Caretaker matchCaretaker);

	void restoreState(Caretaker matchCaretaker);

	boolean save(Persistence save);

	Player currentPlayer();

	Coordinate currentPlayerPosition();

	int currentTurnID();

	Board board();

	String transcribe();

	int numberMoves();

	int numberRounds();

	int positionInStartingOrder(int id);

	List<Integer> activePlayerIDs();

	int totalPlayerCount();

	List<Integer> winnerIDs();

	List<Card> startingLoadout();

	boolean isOver();

	BoardStatistics boardStatistics();

	void playCard(Card playedCard, Coordinate[] targets) throws FaultyConnection;

	void executeCheatMove(Card card, Move move);

	List<IncompleteMove> selectBotMoves();

	Optional<Ship> shipAtCoordinate(Coordinate coordinate);

	int maxLane();

	int maxProgress();

	void placeEntity(Coordinate position, Entity entity);

	boolean currentPlayerIsInactive();

	void refreshRemote() throws FaultyConnection;

	boolean isKnownToBeStale();

	boolean hasTurn();

	boolean hasTurn(int playerID);

	@Override
	void close() throws FaultyConnection;

	List<Player> allPlayers();
}
