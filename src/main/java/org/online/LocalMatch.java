package org.online;

import org.memento.Caretaker;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.board.stats.BoardStatistics;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.moves.IncompleteMove;
import org.model.moves.Move;
import org.model.player.Player;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;

import java.util.List;
import java.util.Optional;

/**
* <p>Repräsentiert eine lokale Partie, die auf einem einzigen Rechner gespielt wird. Diese Klasse
* ist Teil des <strong>Proxy Patterns</strong>.</p>
*
* <p>Das {@link LocalMatch} ist ein dünner Wrapper um ein Match zur Verwendung in einem Kontext, in
* dem unbekannt bleiben soll, ob es sich um eine Online-Partie handelt oder nicht. In einigen
* Methoden unterscheidet sich diese Klasse dennoch von Match: Beide zusammenzulegen würde bedeuten,
* Spiellogik mit Online-Konzepten zu vermischen (z. B. {@link #isKnownToBeStale()} und
* {@link #hasTurn()}).</p>
*/
public class LocalMatch implements MatchProxy
{
	private final Match match;

	public LocalMatch(Match match)
	{
		this.match = match;
	}

	@Override
	public boolean isLocal()
	{
		return true;
	}

	@Override
	public void endTurn()
	{
		match.endTurn();
	}

	@Override
	public void saveState(Caretaker matchCaretaker)
	{
		matchCaretaker.saveState(match);
	}

	@Override
	public void restoreState(Caretaker matchCaretaker)
	{
		matchCaretaker.restoreState(match);
	}

	@Override
	public boolean save(Persistence save)
	{
		return save.save(match);
	}

	@Override
	public Player currentPlayer()
	{
		return match.currentPlayer();
	}

	@Override
	public Coordinate currentPlayerPosition()
	{
		return match.currentPlayerPosition();
	}

	@Override
	public int currentTurnID()
	{
		return match.currentTurnID();
	}

	@Override
	public Board board()
	{
		return match.board();
	}

	@Override
	public String transcribe()
	{
		return match.transcribe();
	}

	@Override
	public int numberMoves()
	{
		return match.numberMoves();
	}

	@Override
	public int numberRounds()
	{
		return match.numberRounds();
	}

	@Override
	public int positionInStartingOrder(int id)
	{
		return match.positionInStartingOrder(id);
	}

	@Override
	public List<Integer> activePlayerIDs()
	{
		return match.activePlayerIDs();
	}

	@Override
	public int totalPlayerCount()
	{
		return match.totalPlayerCount();
	}

	@Override
	public List<Integer> winnerIDs()
	{
		return match.winnerIDs();
	}

	@Override
	public List<Card> startingLoadout()
	{
		return match.startingLoadout();
	}

	@Override
	public List<Player> allPlayers()
	{
		return match.allPlayers();
	}

	@Override
	public boolean isOver()
	{
		return match.isOver();
	}

	@Override
	public BoardStatistics boardStatistics()
	{
		return match.boardStatistics();
	}

	@Override
	public void playCard(Card playedCard, Coordinate[] targets)
	{
		match.currentPlayerPlayCard(playedCard, targets);
	}

	@Override
	public void executeCheatMove(Card card, Move move)
	{
		match.executeCheatMove(card, move);
	}

	@Override
	public List<IncompleteMove> selectBotMoves()
	{
		return match.selectBotMoves();
	}

	@Override
	public Optional<Ship> shipAtCoordinate(Coordinate coordinate)
	{
		return match.shipAtCoordinate(coordinate);
	}

	@Override
	public int maxLane()
	{
		return match.maxLane();
	}

	@Override
	public int maxProgress()
	{
		return match.maxProgress();
	}

	@Override
	public void placeEntity(Coordinate position, Entity entity)
	{
		match.placeEntity(position,entity);
	}

	@Override
	public boolean currentPlayerIsInactive()
	{
		return match.currentPlayerIsInactive();
	}

	@Override
	public void refreshRemote() throws FaultyConnection
	{
		/*
			Needed for the interface, but since there is no remote interaction in a local match,
			there is nothing to do here.
		*/
	}

	@Override
	public boolean isKnownToBeStale()
	{
		return false;
	}

	@Override
	public boolean hasTurn()
	{
		return true;
	}

	@Override
	public boolean hasTurn(int playerID)
	{
		return match.currentTurnID() == playerID;
	}

	@Override
	public void close() throws FaultyConnection
	{
		/*
			Needed for the interface, but since there is no remote interaction in a local match,
			there is nothing to do here.
		*/
	}

}
