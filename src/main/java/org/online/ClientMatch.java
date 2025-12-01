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
import org.model.moves.Move;
import org.model.player.Player;
import org.online.rawnetwork.Connection;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;
import org.util.UnderConstruction;

import java.util.*;

public class ClientMatch implements MatchProxy
{
	private Match match;
	private final Connection connection;
	private final DeSerializer deSerializer = new DeSerializer();
	private final int ownId;

	public ClientMatch(int playerId, Connection connection) throws FaultyConnection
	{
		this.ownId = playerId;
		this.connection = connection;

		refreshRemote();
	}

	@Override
	public void endTurn() throws FaultyConnection
	{
		refreshRemote();

		// Although the 'official' end of the turn can only be decided by the host,
		// we do some dead reckoning here, ending the turn on our local version of the match
		// as well.
		// This way, calls to methods like hasTurn() immediately indicate the change.
		match.endTurn();

		var serializedCommand
			= deSerializer.serialize(new CommandToEndTurn(), CommandForHost.class);
		connection.sendLine(serializedCommand);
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
	public int positionInStartingOrder(Player player)
	{
		return match.positionInStartingOrder(player);
	}

	@Override
	public List<Player> startingPlayerOrder()
	{
		return match.startingPlayerOrder();
	}

	@Override
	public List<Integer> activePlayers()
	{
		return match.activePlayerIDs();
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
	public List<Player> winners()
	{
		return match.winners();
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
	public BoardStatistics boardStatistics()
	{
		return match.boardStatistics();
	}

	@Override
	public void currentPlayerPlayCard(Card playedCard, Coordinate[] targets) throws FaultyConnection
	{
		refreshRemote();

		var serializedCommand
			= deSerializer.serialize(
				new CommandToMakeMove(playedCard, targets),
				CommandForHost.class);
		connection.sendLine(serializedCommand);
	}

	@Override
	public void executeCheatMove(Card card, Move move)
	{
		throw new UnderConstruction();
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
		do
		{
			Optional<String> receivedMessage;
			while((receivedMessage = connection.readLine()).isPresent())
			{
				match = deSerializer.deserialize(receivedMessage.get(), Match.class);
			}
		}
		while(match == null);
	}

	@Override
	public boolean hasTurn()
	{
		return match.currentTurn() == ownId;
	}

	@Override
	public void close() throws FaultyConnection
	{
		connection.close();
		refreshRemote();
	}
}
