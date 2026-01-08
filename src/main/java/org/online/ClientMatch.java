package org.online;

import org.de_serialization.DeSerializer;
import org.de_serialization.SHA256;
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
import org.online.rawnetwork.Connection.*;
import org.online.rawnetwork.FaultyConnection;
import org.saveload.Persistence;
import org.util.UnderConstruction;

import java.util.*;

public class ClientMatch implements MatchProxy
{
	private Match match;
	private Integer ownID;

	private final Connection connection;
	private boolean isKnownToBeStale;

	private final DeSerializer deSerializer = new DeSerializer();
	private final SHA256 sha256 = new SHA256();

	public ClientMatch(String name, Connection connection) throws FaultyConnection
	{
		this.connection = connection;
		sendHello(name);

		refreshRemote();
	}

	public ClientMatch(int playerID, Connection connection) throws FaultyConnection
	{
		this.ownID = playerID;
		this.connection = connection;

		refreshRemote();
	}

	private void sendHello(String name) throws FaultyConnection
	{
		var clientHello = deSerializer.serialize(new ClientHello(name), ClientHello.class);
		connection.write(clientHello);
	}

	@Override
	public boolean isLocal()
	{
		return false;
	}

	@Override
	public int ownID()
	{
		return ownID;
	}

	@Override
	public void endTurn() throws FaultyConnection
	{
		refreshRemote();
		var assumptionHash = sha256.encodeText(deSerializer.serialize(match, Match.class));

		var serializedCommand
			= deSerializer.serialize(new CommandToEndTurn(assumptionHash), CommandForHost.class);
		connection.write(serializedCommand);

		isKnownToBeStale = true;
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
	public void playCard(Card playedCard, Coordinate[] targets) throws FaultyConnection
	{
		refreshRemote();

		var assumptionHash = sha256.encodeText(deSerializer.serialize(match, Match.class));

		var serializedCommand
			= deSerializer.serialize(
				new CommandToPlayCard(playedCard, targets, assumptionHash),
				CommandForHost.class);

		connection.write(serializedCommand);

		isKnownToBeStale = true;
	}

	@Override
	public void executeCheatMove(Card card, Move move)
	{
		throw new UnderConstruction();
	}

	@Override
	public List<IncompleteMove> selectBotMoves()
	{
		// The client is not responsible for calculating bot moves.
		return List.of();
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
		match.placeEntity(position, entity);
	}

	@Override
	public boolean currentPlayerIsInactive()
	{
		return match.currentPlayerIsInactive();
	}

	@Override
	public void refreshRemote() throws FaultyConnection
	{
		do
		{
			Optional<Transmission> receivedMessage;
			while((receivedMessage = connection.read()).isPresent())
			{
				switch(receivedMessage.get())
				{
					case Fin _ -> handleConnectionClosedByHost();
					case Message(var line) -> processIncomingMessage(line);
				}
			}
		}
		while(match == null || ownID == null);
	}

	private void processIncomingMessage(String line)
	{
		var receivedCommand
			= deSerializer.deserialize(line, CommandForClient.class);

		switch(receivedCommand)
		{
			case CommandToUpdateState(var state) -> match = state;
			case CommandToAssignID(var id) -> ownID = id;
		}
		isKnownToBeStale = false;
	}

	private void handleConnectionClosedByHost() throws FaultyConnection
	{
		if(!match.isOver() && !connection.isClosed())
		{
			throw new FaultyConnection();
		}
	}

	@Override
	public boolean isKnownToBeStale()
	{
		return isKnownToBeStale;
	}

	@Override
	public boolean hasTurn()
	{
		return match.currentTurnID() == ownID;
	}

	@Override
	public boolean hasTurn(int playerID)
	{
		return match.currentTurnID() == playerID;
	}

	@Override
	public void close() throws FaultyConnection
	{
		connection.close();
	}

	@Override
	public List<Player> allPlayers()
	{
		return match.allPlayers();
	}
}
