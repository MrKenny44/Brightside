package org.model.match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.controller.MatchController;
import org.model.board.*;
import org.model.cards.*;
import org.model.player.ComputerPlayer;
import org.model.player.HumanPlayer;
import org.model.player.Player;

/**
 * <p>Setup wird verwendet, um ein neues {@link Match} Objekt zu erstellen und es in den
 * {@link MatchController} einzubetten.</p>
 *
 * <p>Dafür verwendet diese Klasse das <strong>Builder-Entwurfsmuster</strong>.
 * Das ermöglicht zum einen, dass bestimmte Felder des Matches individuell gesetzt werden können
 * und andere auf ihrem Default-Wert verbleiben können. Zum Anderen wird durch das
 * Builder Pattern verhindert, dass mit dem Konstruktor des Matches, der viele Parameter enthält,
 * direkt interagiert werden muss.</p>
 *
 * <p>Durch die "with"-Methoden kann der Builder verkettet aufgebaut werden und so gezielte
 * Änderungen an der Standardspezifikation eines Matches vorgenommen werden.</p>
 */
public class Setup
{
	public static final int minimumBoardLane = 5;
	public static final int maximumBoardLane = 10;
	public static final int minimumBoardProgress = 12;
	public static final int maximumBoardProgress = 25;
	public static final int minimumPlayerAmount = 2;

	public static final int playerIDStart = 1;
	private int nextPlayerID = playerIDStart;

	Player currentPlayer;
	GameBoard board = getDefaultBoard();
	List<Player> players = new ArrayList<>();
	List<Card> startingLoadout = getDefaultDeck();
	RockSpawner rockSpawner = new RandomRockSpawner();
	boolean shuffledTurnOrder = false;


    /**
     * Erstellung eines MatchControllers, der das neu erstellte Match enthält,
     * finaler Aufruf der Build-Verkettung.
     * @return MatchController, Bindeglied zwischen GUI und Match
     */
    public Match build()
    {
        if(players.size() <= 1)
        {
            int playerCount = board.maxLane(); // Illegal Argument = Default Value
            withHumanPlayers(playerCount);
        }
        if(currentPlayer == null)
        {
            currentPlayer = players.getFirst();
        }
        reorderPlayers();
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
        board = board.prepared(ids);
        // randomize ship order if activated
        if(shuffledTurnOrder)
        {
            reorderPlayers();
        }

        return new Match(startingLoadout, players, board, currentPlayer);
    }

    /**
     * Setzen von einem Kartensatz.
     * @param cards Liste an Karten, die verwendet werden sollen.
     * @return Setup Build Komponente
     */
    public Setup withCards(List<Card> cards)
    {
        if(cards != null && !cards.isEmpty())
        {
            this.startingLoadout = cards;
        }
        return this;
    }

	/**
	 * Setzen von dem startenden Spieler
	 * @param player Spieler, der als Erstes am Zug ist.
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

	/**
	 * Nach dem ersten Spieler ist die Reihenfolge der nächsten Spieler zufällig
	 * @return Setup Build Komponente
	 */
	public Setup withRandomizedTurnOrder(boolean randomizedTurnOrder)
	{
		this.shuffledTurnOrder = randomizedTurnOrder;
		return this;
	}

	/**
	 * GameBoard mit gewünschter Größe erzeugen.
	 * @param maxLane Lane Dimension
	 * @param maxProgress Progress Dimension
	 * @return Setup Build Komponente
	 */
	public Setup withBoard(int maxLane, int maxProgress)
	{
		if(maxLane < minimumBoardLane)
		{
			maxLane = minimumBoardLane;
		}
		if(maxProgress < minimumBoardProgress)
		{
			maxProgress = minimumBoardProgress;
		}

		this.board = new GameBoard(maxLane, maxProgress);
		return this;
	}

	Setup withBoard(GameBoard board)
	{
		this.board = board;
		return this;
	}

	/**
	 * Auswahl eine Rock Spawning Strategie
	 * @param rockSpawner Strategie fürs Spawnen von Rocks
	 * @return Setup Build Komponente
	 */
	public Setup withRockSpawner(RockSpawner rockSpawner)
	{
		this.rockSpawner = rockSpawner;
		return this;
	}

	/**
	 * Gewünschte Anzahl Mitspieler
	 * @param playerCount Anzahl an mitspielenden Spieler
	 * @return Setup Build Komponente
	 */
	public Setup withHumanPlayers(int playerCount)
	{
		for (int i = 1; i <= playerCount; i++)
		{
			Player p = new HumanPlayer(nextPlayerID);
			p.setName(getDefaultPlayerName(nextPlayerID++));
			players.add(p);
		}
		return this;
	}

	/**
	 * Gewünschte Spielerliste
	 * @param players Liste an menschlichen Spielern
	 * @return Setup Build Komponente
	 */
	public Setup withHumanPlayers(List<HumanPlayer> players)
	{
		this.players.addAll(players);
		return this;
	}

	/**
	 * Hinzufügen gewünschter Computergegner
	 * @param computerPlayers Liste an Computergegnern
	 * @return Setup Build Komponente
	 */
	public Setup withComputerPlayers(List<ComputerPlayer> computerPlayers)
	{
		insertComputerPlayerIDs(computerPlayers);
		players.addAll(computerPlayers);
		return this;
	}

	private int[] getPlayerIds()
	{
		int[] ids = new int[players.size()];
		for (int i = 0; i < players.size(); i++)
		{
			ids[i] = players.get(i).getPlayerID();
		}
		return ids;
	}

	private String getDefaultPlayerName(int id)
	{
		return "Spieler " + id;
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
		if(shuffledTurnOrder)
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
		return new GameBoard(minimumBoardLane,minimumBoardProgress);
	}

	private void insertComputerPlayerIDs(List<ComputerPlayer> players)
	{
		for (ComputerPlayer p : players)
		{
			p.setID(nextPlayerID++);
		}
	}

}
