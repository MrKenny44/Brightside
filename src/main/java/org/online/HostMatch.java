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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
* <p>Repräsentiert eine online gehostete Partie. Diese Klasse ist Teil des
* <strong>Proxy Patterns</strong>.</p>
*
* <p>{@link HostMatch} verwendet intern ein {@link LocalMatch} als die eigentliche Spiellogik, die
* um die Online-Features nur ergänzt wird (Remote Proxy). Zu diesen Features gehören die
* Validierung von Anfragen durch die Clients, sowie das Weiterleiten von Updates an alle Mitspieler,
* wenn einer von ihnen auf den Zustand der Partie einwirkt (z. B. einen Zug macht) oder die
* Verbindung verliert.</p>
*/
public class HostMatch implements MatchProxy
{
	private final Match match;
	private final int ownID;

	private final Map<Integer, Connection> clients = new HashMap<>();
	private boolean clientsAreStale = false;

	private final DeSerializer deSerializer = new DeSerializer();
	private final SHA256 sha256 = new SHA256();

	public HostMatch(Match match, int playerID)
	{
		this.match = match;
		this.ownID = playerID;
	}

	public HostMatch connectToClient(int clientPlayerId, Connection connection)
	{
		if(clientPlayerId != ownID)
		{
			clients.put(clientPlayerId, connection);
			clientsAreStale = true;

			refreshRemote();
		}
		return this;
	}

	@Override
	public boolean isLocal()
	{
		return false;
	}

	@Override
	public void endTurn()
	{
		if(hasTurn() || match.currentPlayer().isComputer() || match.currentPlayerIsInactive())
		{
			match.endTurn();
			clientsAreStale = true;
		}
	}

	@Override
	public void saveState(Caretaker matchCaretaker)
	{
		// Resetting is not allowed in an online match, so this does nothing.
	}

	@Override
	public void restoreState(Caretaker matchCaretaker)
	{
		// Resetting is not allowed in an online match, so this does nothing.
	}

	@Override
	public boolean save(Persistence save)
	{
		// Saving and loading is not supported in an online match.
		return false;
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
	public void playCard(Card playedCard, Coordinate[] targets)
	{
		if(hasTurn() || currentPlayer().isComputer())
		{
			match.currentPlayerPlayCard(playedCard, targets);
			clientsAreStale = true;
		}
	}

	@Override
	public void executeCheatMove(Card card, Move move)
	{
		if(hasTurn())
		{
			match.executeCheatMove(card, move);
			clientsAreStale = true;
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
	public void refreshRemote()
	{
		for(var mapping : clients.entrySet())
		{
			var clientPlayerID = mapping.getKey();
			var clientConnection = mapping.getValue();

			try
			{
				processClientCommands(clientPlayerID, clientConnection);
			}
			catch(FaultyConnection _)
			{
				kick(clientPlayerID);
			}
		}

		if(clientsAreStale)
		{
			for(var mapping : clients.entrySet())
			{
				var clientPlayerID = mapping.getKey();
				var clientConnection = mapping.getValue();

				try
				{
					updateClient(clientConnection);
				}
				catch(FaultyConnection _)
				{
					kick(clientPlayerID);
				}
			}
			clientsAreStale = false;
		}
	}

	@Override
	public boolean isKnownToBeStale()
	{
		return false;
	}

	private void processClientCommands(int clientID, Connection connection)
		throws FaultyConnection
	{
		Optional<Transmission> receivedMessage;
		while((receivedMessage = connection.read()).isPresent())
		{
			switch(receivedMessage.get())
			{
				case Fin _ -> kick(clientID);
				case Message(var line) -> processIncomingMessage(clientID, line);
			}
		}
	}

	private void kick(int clientID)
	{
		match.kick(clientID);

		try
		{
			clients.get(clientID).close();
		}
		catch(FaultyConnection _)
		{
		}
	}

	private void processIncomingMessage(int clientID, String line)
	{
		if(hasTurn(clientID))
		{
			var command
				= deSerializer.deserialize(line, CommandForHost.class);

			var ownStateAsText = deSerializer.serialize(match, Match.class);
			var clientsAssumptionHash = command.assumptionHash();

			if(sha256.verifyHash(ownStateAsText, clientsAssumptionHash))
			{
				switch(command)
				{
					case CommandToPlayCard(Card playedCard, Coordinate[] targets, _) ->
						match.currentPlayerPlayCard(playedCard, targets);

					case CommandToEndTurn _ -> match.endTurn();
				}

				clientsAreStale = true;
			}
		}
	}

	private void updateClient(Connection connection) throws FaultyConnection
	{
		var command = new CommandToUpdateState(match);
		connection.write(deSerializer.serialize(command, CommandToUpdateState.class));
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
		for(var clientConnection : clients.values())
		{
			clientConnection.close();
		}

		refreshRemote();
	}

	@Override
	public List<Player> allPlayers()
	{
		return match.allPlayers();
	}
}
