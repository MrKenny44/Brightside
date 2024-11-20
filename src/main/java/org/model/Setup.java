package org.model;

import org.model.cards.Card;

import java.util.ArrayList;
import java.util.List;

/**
 * Setup: This class is for generating a new match using builder pattern.
 *
 * @author Florian Boekholder, Mohammad El-Charif, Trygve de Freese
 * @version 1.0 from 20.11.2024
 */
public class Setup
{

    Player currentPlayer;
    Board board;
    List<Player> players;
    List<Card> cardSelection = new ArrayList<>();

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

    public Setup withCurrentPlayer(Player player)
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
        this.currentPlayer = players.get(0);
        return this;
    }

    public Match build() {
        return new Match(this);
    }

}
