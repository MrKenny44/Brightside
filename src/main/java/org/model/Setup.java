package org.model;

import java.util.ArrayList;
import java.util.List;

import org.controller.MatchController;
import org.model.board.Board;
import org.model.cards.*;
import org.saveload.SlotSave;

/**
 * This class is used for implementing the <strong>Builder Desgin Pattern</strong>.
 * In this case, builder is used to dynamically generate a new match and hand it to the MatchController.
 * With builder, it can be avoided to directly have to interact with the complex constructor of Match that contains many parameters.
 * Therefore, it allows to not set all fields of the constructor, so that a valid match can be created with individually set parameters
 * and preset values.
 */
public class Setup
{

    Player currentPlayer;
    Board board = getDefaultBoard();
    List<Player> players = getDefaultPlayers();
    List<Card> cardSelection = getDefaultDeck();
    String mementoSaveSlot = SlotSave.SAVE_SLOT_AUTO;

    public Setup withCards(List<Card> cards)
    {
        this.cardSelection = cards;
        for (Player player : players)
        {
            Loadout loadout = new Loadout(cards);
            player.setLoadout(loadout);
        }
        return this;
    }

    public Setup withStartingPlayer(Player player)
    {
        this.currentPlayer = player;
        return this;
    }

    public Setup withBoard(int maxLane, int maxProgress)
    {
        this.board = new Board(maxLane, maxProgress);
        return this;
    }

    public Setup withPlayers(int playerCount)
    {
        if(playerCount <= 0) {
            playerCount = board.maxLane(); // Illegal Argument = Default Value
        }
        List<Player> players = new ArrayList<>();
        for (int i = 1; i <= playerCount; i++)
        {
            Loadout loadout = new Loadout(cardSelection);
            Player p = new Player(i, loadout);
            players.add(p);
        }
        this.players = players;
        this.currentPlayer = players.getFirst();
        return this;
    }

    /**
     * Developer purpose only
     * @return setup builderComponent
     */
    public Setup withDevSave()
    {
        this.mementoSaveSlot = SlotSave.SAVE_SLOT_DEV;
        return this;
    }

    public MatchController build() {
        if(currentPlayer == null)
        {
            currentPlayer = players.getFirst();
        }
        if(players.isEmpty() || players.size() > board.maxLane())
        {
            int playerCount = board.maxLane(); // Illegal Argument = Default Value
            withPlayers(playerCount);
        }
        int[] ids = getPlayerIds();
        board = board.prepared(ids);
        Match match = new Match(cardSelection, players, board, currentPlayer, mementoSaveSlot);
        return new MatchController(match);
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

    private List<Player> getDefaultPlayers()
    {
        List<Player> players = new ArrayList<>();
        players.add(new Player(1, new Loadout(getDefaultDeck())));
        players.add(new Player(2, new Loadout(getDefaultDeck())));
        players.add(new Player(3, new Loadout(getDefaultDeck())));
        players.add(new Player(4, new Loadout(getDefaultDeck())));
        return players;
    }

    private Board getDefaultBoard()
    {
        return new Board(5,10);
    }

}
