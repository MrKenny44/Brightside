package org.model;

import org.model.cards.Card;

import java.util.ArrayList;
import java.util.List;

public class MatchBuilder {

    int currentPlayer;
    Board board;
    List<Player> players;
    List<Card> cardSelection = new ArrayList<>();

    public MatchBuilder withCards(List<Card> cards) {
        if(players.isEmpty()){
            this.cardSelection = cards;
            return this;
        }
        for (Player player : players) {
            Loadout loadout = new Loadout(cardSelection);
            player.setLoadout(loadout);
        }
        return this;
    }

    public MatchBuilder withCurrentPlayer() {
        this.currentPlayer = players.get(0).getPlayerID();
        return this;
    }

    public MatchBuilder withBoard(int boardWidth, int boardLength) {
        //Board b = new Board(boardWidth, boardLength);
        //this.board = b;
        return this;
    }

    public MatchBuilder withPlayers(int playerCount) {
        List<Player> players = new ArrayList<>();
        for (int i = 0; i < playerCount; i++) {
            Loadout loadout = new Loadout(cardSelection);
            Player p = new Player(i, loadout);
            players.add(p);
        }
        this.players = players;
        return this;
    }

    public Match build() {
        return new Match(this);
    }

}
