package org.model;

import java.util.ArrayList;
import java.util.List;

public class Setup
{

    Player currentPlayer;
    Board board = getDefaultBoard();
    List<Player> players = getDefaultPlayers();
    List<Card> cardSelection = getDefaultDeck();

    public Setup withCards(List<Card> cards)
    {
        if(players.isEmpty())
        {
            this.cardSelection = cards;
            return this;
        }
        for (Player player : players)
        {
            Loadout loadout = new Loadout(cardSelection);
            player.setLoadout(loadout);
        }
        return this;
    }

    public Setup withStartingPlayer(Player player)
    {
        this.currentPlayer = player;
        return this;
    }

    public Setup withBoard(int boardWidth, int boardLength)
    {
        //Board b = new Board(boardWidth, boardLength);
        //this.board = b;
        return this;
    }

    public Setup withPlayers(int playerCount)
    {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++)
        {
            Player p;
            if (cardSelection.isEmpty()) {
                p = new Player(i);
            } else {
                Loadout loadout = new Loadout(cardSelection);
                p = new Player(i, loadout);
            }
            players.add(p);
        }
        this.players = players;
        this.currentPlayer = players.getFirst();
        return this;
    }

    public Match build() {
        if(currentPlayer == null) {
            currentPlayer = players.getFirst();
        }
        return new Match(this);
    }

    private List<Card> getDefaultDeck() {
        List<Card> cards = new ArrayList<>();
        cards.add(Card.BROADSIDE_RIGHT);
        cards.add(Card.BROADSIDE_LEFT);
        cards.add(Card.FORWARD_ONE);
        cards.add(Card.FORWARD_TWO);
        cards.add(Card.FORWARD_TWO);
        cards.add(Card.STEER);
        cards.add(Card.STEER);
        cards.add(Card.STEER);
        cards.add(Card.HOOK);
        cards.add(Card.RAM);
        cards.add(Card.LAY_MINES);
        cards.add(Card.MANEUVER);
        return cards;
    }

    private List<Player> getDefaultPlayers() {
        List<Player> players = new ArrayList<>();
        players.add(new Player(0));
        players.add(new Player(1));
        players.add(new Player(2));
        players.add(new Player(3));
        return players;
    }

    private Board getDefaultBoard() {
        //Board board = new Board(5,10);
        return null;
    }
    

}
