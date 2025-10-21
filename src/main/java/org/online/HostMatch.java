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
import org.model.player.Player;
import org.online.rawnetwork.Connection;
import org.saveload.Persistence;

import java.util.List;
import java.util.Optional;

public class HostMatch implements MatchProxy
{
	private LocalMatch localMatch;
	private Connection connection;

	public HostMatch(Match match, Connection connection)
	{
		this.localMatch = new LocalMatch(match);
		this.connection = connection;
	}

	@Override
	public void endTurn()
	{

	}

	@Override
	public boolean saveState(Caretaker matchCaretaker)
	{
		return false;
	}

	@Override
	public boolean restoreState(Caretaker matchCaretaker)
	{
		return false;
	}

	@Override
	public boolean save(Persistence save)
	{
		return false;
	}

	@Override
	public Player activePlayerByID(int id)
	{
		return null;
	}

	@Override
	public Coordinate currentPlayerPosition()
	{
		return null;
	}

	@Override
	public int currentTurn()
	{
		return 0;
	}

	@Override
	public Board board()
	{
		return null;
	}

	@Override
	public String transcribe()
	{
		return "";
	}

	@Override
	public int numberMoves()
	{
		return 0;
	}

	@Override
	public int numberTurns()
	{
		return 0;
	}

	@Override
	public int numberRounds()
	{
		return 0;
	}

	@Override
	public List<Player> players()
	{
		return List.of();
	}

	@Override
	public List<Integer> activePlayers()
	{
		return List.of();
	}

	@Override
	public List<Card> startingLoadout()
	{
		return List.of();
	}

	@Override
	public boolean isOver()
	{
		return false;
	}

	@Override
	public Optional<BoardStatistics> boardStatistics()
	{
		return Optional.empty();
	}

	@Override
	public void currentPlayerPlayCard(Card playedCard, Coordinate[] targets)
	{

	}

	@Override
	public List<IncompleteMove> selectBotMoves()
	{
		return List.of();
	}

	@Override
	public Optional<Ship> shipAtCoordinate(Coordinate coordinate)
	{
		return Optional.empty();
	}

	@Override
	public int currentPlayerHandSize()
	{
		return 0;
	}

	@Override
	public int maxLane()
	{
		return 0;
	}

	@Override
	public int maxProgress()
	{
		return 0;
	}

	@Override
	public void placeEntity(Coordinate position, Entity entity)
	{

	}

	@Override
	public boolean currentPlayerHasWon()
	{
		return false;
	}
}
