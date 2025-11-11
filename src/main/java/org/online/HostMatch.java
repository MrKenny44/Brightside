package org.online;

import org.de_serialization.DeSerializer;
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
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;
import org.util.UnderConstruction;

import java.util.List;
import java.util.Optional;

public class HostMatch implements MatchProxy
{
	private final DeSerializer deSerializer;
	private final Match match;
	private final ConnectionListener connection;
	private final int ownId;

	public HostMatch(Match match, int playerId, Connection connection)
	{
		this.match = match;
		this.ownId = playerId;
		this.connection = new ConnectionListener(connection);
		deSerializer = new DeSerializer();

		try
		{
			this.connection.sendLine(deSerializer.serialize(this.match));
		}
		catch(FaultyConnection _)
		{
			throw new RuntimeException();
		}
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
	public Player activePlayerByID(int id)
	{
		return match.activePlayerByID(id);
	}

	@Override
	public Coordinate currentPlayerPosition()
	{
		return match.currentPlayerPosition();
	}

	@Override
	public int currentTurn()
	{
		return match.currentTurn();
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
	public int numberTurns()
	{
		return match.numberTurns();
	}

	@Override
	public int numberRounds()
	{
		return match.numberRounds();
	}

	@Override
	public List<Player> players()
	{
		return match.players();
	}

	@Override
	public List<Integer> activePlayers()
	{
		return match.activePlayers();
	}

	@Override
	public List<Card> startingLoadout()
	{
		return match.startingLoadout();
	}

	@Override
	public boolean isOver()
	{
		return match.isOver();
	}

	@Override
	public Optional<BoardStatistics> boardStatistics()
	{
		return match.boardStatistics();
	}

	@Override
	public void currentPlayerPlayCard(Card playedCard, Coordinate[] targets)
	{
		match.currentPlayerPlayCard(playedCard, targets);
		DeSerializer deSerializer = new DeSerializer();
		try
		{
			connection.sendLine(deSerializer.serialize(match));
		}
		catch(FaultyConnection _)
		{
			throw new RuntimeException();
		}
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
	public int currentPlayerHandSize()
	{
		return match.currentPlayerHandSize();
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
		match.placeEntity(position, entity);
	}

	@Override
	public boolean currentPlayerHasWon()
	{
		return match.currentPlayerHasWon();
	}

	@Override
	public void refreshRemote() throws FaultyConnection
	{
		if(match.currentTurn() != ownId)
		{
			var receivedMessages = connection.receivedMessages();
			for(var msg : receivedMessages)
			{
				var command = deSerializer.deserialize(msg, CommandToMakeMove.class);
				match.currentPlayerPlayCard(command.playedCard(), command.targets());
			}
		}
		connection.sendLine(deSerializer.serialize(match));
	}

	@Override
	public boolean hasTurn()
	{
		throw new UnderConstruction("wow");
	}

	@Override
	public void close() throws FaultyConnection
	{
		connection.close();
		refreshRemote();
	}
}
