package org.model.match;

import java.util.*;

import org.model.board.*;
import org.model.board.stats.BoardStatistics;
import org.model.cards.*;
import org.model.player.ComputerPlayer;
import org.model.player.HumanPlayer;
import org.model.player.Player;

/**
 * <p>Setup wird verwendet, um ein neues {@link Match} Objekt zu erstellen.</p>
 *
 * <p>Dafür verwendet diese Klasse das <strong>Builder-Entwurfsmuster</strong>. Das ermöglicht zum
 * einen, dass bestimmte Felder des Matches individuell gesetzt werden können und andere auf ihrem
 * Default-Wert verbleiben können. Damit bietet das Setup eine handlichere Alternative zum
 * Konstruktor des Matches, der viele Parameter enthält.</p>
 *
 * <p>Die "with"-Methoden geben das veränderte Setup ({@code this}) zurück, können also verkettet
 * aufgerufen werden, um so gezielte Änderungen an der Standardspezifikation eines Matches
 * vorzunehmen.</p>
 */
public class Setup
{
	public static final int MINIMUM_BOARD_LANE = 5;
	public static final int MAXIMUM_BOARD_LANE = 10;
	public static final int MINIMUM_BOARD_PROGRESS = 12;
	public static final int MAXIMUM_BOARD_PROGRESS = 25;
	public static final int MINIMUM_PLAYER_AMOUNT = 2;
	public static final int STARTING_HAND_SIZE = 3;
	public static final int DEFAULT_DRAW_AMOUNT = 2;

	public static final int PLAYER_ID_START = 1;
	private int nextPlayerID = PLAYER_ID_START;

	Player currentPlayer;
	GameBoard board = getDefaultBoard();
	List<Player> players = new ArrayList<>();
	List<Card> startingLoadout = getDefaultDeck();
	RockSpawner rockSpawner = new RandomRockSpawner();
	boolean mixTurnOrder = true;
	boolean keepTurnOrderTopToBottom = true;
	BoardStatistics boardStatistics = new BoardStatistics();


    /**
     * Erstellt ein Match, nach den zuvor angegebenen Spezifikationen.
     *
     * @return Das fertige Match
     */
    public Match build()
    {
        if(players.size() <= 1)
        {
            int playerCount = board.maxLane(); // illegal argument => use default value
            withHumanPlayers(playerCount);
        }

        if(currentPlayer == null)
        {
            currentPlayer = players.getFirst();
        }

		if(mixTurnOrder)
		{
	        reorderPlayers();
		}

        for(Player p : players)
        {
            p.setLoadout(new Loadout(startingLoadout));
        }
        if(players.size() > board.maxLane())
        {
            withBoard(players.size(), board.maxProgress());
        }



        int[] ids = getPlayerIds();
        board = new GameBoard(board.maxLane(), board.maxProgress(), rockSpawner);
		board.setBoardStatistics(boardStatistics);
        board = board.prepared(ids);
        // randomize ship order if activated
        if(!keepTurnOrderTopToBottom)
        {
            reorderPlayers();
        }

        return new Match(startingLoadout, players, board, currentPlayer);
    }

    public int nextPlayerID()
	{
		return nextPlayerID;
	}

	public List<Player> allPlayers()
	{
		return players;
	}

    /**
     * Legt den Kartensatz fest, mit dem alle Spieler beginnen.
     *
     * @param cards Liste an Karten, die verwendet werden sollen.
     * @return Setup Build Komponente
     */
    public Setup withStartingCards(List<Card> cards)
    {
        if(cards != null && !cards.isEmpty())
        {
            this.startingLoadout = cards;
        }
        return this;
    }

	/**
	 * Legt den Startspieler fest.
	 *
	 * @param player Spieler, der als Erstes am Zug ist. Der übergebene Spieler muss mit dem
	 * gewünschten Startspieler identisch sein, ({@code ==}), nicht nur gleichwertig
	 * ({@code .equals(...)}).
	 *
	 * @return Setup Build Komponente
	 */
	public Setup withStartingPlayer(Player player)
	{
		if(players.contains(player))
		{
			this.currentPlayer = player;
		}
		return this;
	}

	public Setup withTurnOrderMixed(boolean mixTurnOrder)
	{
		this.mixTurnOrder = mixTurnOrder;
		return this;
	}

	/**
	 * Nach dem ersten Spieler ist die Reihenfolge der nächsten Spieler zufällig.
	 *
	 * @return Setup Build Komponente
	 */
	public Setup withTurnOrderKeptTopToBottom(boolean keepTurnOrderTopToBottom)
	{
		this.keepTurnOrderTopToBottom = keepTurnOrderTopToBottom;
		return this;
	}

	/**
	 * Legt die Spielfeldgröße fest.
	 *
	 * @param maxLane Lane Dimension
	 * @param maxProgress Progress Dimension
	 * @return Setup Build Komponente
	 */
	public Setup withBoard(int maxLane, int maxProgress)
	{
		if(maxLane < MINIMUM_BOARD_LANE)
		{
			maxLane = MINIMUM_BOARD_LANE;
		}
		if(maxProgress < MINIMUM_BOARD_PROGRESS)
		{
			maxProgress = MINIMUM_BOARD_PROGRESS;
		}

		this.board = new GameBoard(maxLane, maxProgress);
		return this;
	}

	/**
	 * Legt die zu verwendende Rock Spawning Strategie fest.
	 *
	 * @param rockSpawner Strategie fürs Spawnen von Rocks
	 * @return Setup Build Komponente
	 */
	public Setup withRockSpawner(RockSpawner rockSpawner)
	{
		this.rockSpawner = rockSpawner;
		return this;
	}

	/**
	 * Legt die Anzahl der menschlichen Spieler fest.
	 *
	 * @param playerCount Anzahl an mitspielenden Spieler
	 * @return Setup Build Komponente
	 */
	public Setup withHumanPlayers(int playerCount)
	{
		for(int i = 1; i <= playerCount; i++)
		{
			Player p = new HumanPlayer(nextPlayerID);
			players.add(p);
			advanceToNextUnusedID();
		}
		return this;
	}

	public Setup withHumanPlayers(HumanPlayer... playersToAdd)
	{
		return this.withHumanPlayers(Arrays.asList(playersToAdd));
	}

	/**
	 * Legt bestimmte Spieler fest, die am Spiel teilnehmen.
	 *
	 * @param playersToAdd Liste an menschlichen Spielern
	 * @return Setup Build Komponente
	 */
	public Setup withHumanPlayers(List<HumanPlayer> playersToAdd)
	{
		players.addAll(playersToAdd);
		advanceToNextUnusedID();
		return this;
	}

	public Setup withComputerPlayers(ComputerPlayer... bots)
	{
		return this.withComputerPlayers(Arrays.asList(bots));
	}

	/**
	 * Fügt Computergegner hinzu, die am Spiel teilnehmen.
	 *
	 * @param computerPlayers Liste an Computergegnern
	 * @return Setup Build Komponente
	 */
	public Setup withComputerPlayers(List<ComputerPlayer> computerPlayers)
	{
		for(var bot : computerPlayers)
		{
			bot.setPlayerID(nextPlayerID);
			players.add(bot);
			advanceToNextUnusedID();
		}
		return this;
	}

	private int[] getPlayerIds()
	{
		int[] ids = new int[players.size()];
		for (int i = 0; i < players.size(); i++)
		{
			ids[i] = players.get(i).playerID();
		}
		return ids;
	}

	private List<Card> getDefaultDeck()
	{
		List<Card> cards = new ArrayList<>();
		cards.add(new BroadsideLeft());
		cards.add(new BroadsideRight());
		cards.add(new ForwardOne());
		cards.add(new ForwardTwo());
		cards.add(new ForwardTwo());
		cards.add(new Steer());
		cards.add(new Steer());
		cards.add(new Steer());
		cards.add(new Hook());
		cards.add(new Ram());
		cards.add(new LayMines());
		cards.add(new Maneuver());
		return cards;
	}

	private void reorderPlayers()
	{
		if(!keepTurnOrderTopToBottom)
		{
			Collections.shuffle(players);
		}
		else
		{
			players.remove(currentPlayer);
			Collections.shuffle(players);
			players.addFirst(currentPlayer);
		}
	}

	private GameBoard getDefaultBoard()
	{
		return new GameBoard(MINIMUM_BOARD_LANE, MINIMUM_BOARD_PROGRESS);
	}

	private void advanceToNextUnusedID()
	{
		nextPlayerID = players.stream()
			.map(Player::playerID)
			.max(Comparator.comparingInt(a -> a))
			.map((highestUsed -> highestUsed + 1))
			.orElse(PLAYER_ID_START);
	}

}
