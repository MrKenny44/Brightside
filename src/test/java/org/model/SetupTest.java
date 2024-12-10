package org.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.model.cards.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SetupTest {

    private Setup setup;
    private List<Card> cards;

    @BeforeEach
    public void setUp() {
        setup = new Setup();
        cards = new ArrayList<>();
        cards.add(new Ram());
        cards.add(new Hook());
        cards.add(new Maneuver());
        cards.add(new BroadsideLeft());
        cards.add(new BroadsideRight());
        cards.add(new Steer());
        cards.add(new ForwardOne());
        setup.withCards(cards);
    }


    @Test
    @DisplayName("withBoard should return correct Board size")
    public void withBoard_should_return_correct_board_size(){
        setup.withBoard(3,5).build();
        //Unsauberer Test, muss ggf. angepasst werden wenn Board.java sich ändert
        assertEquals(3, setup.board.width, "Board width should be 3");
        assertEquals(5, setup.board.length, "Board length should be 5");
    }

    @Test
    @DisplayName("withCurrentPlayer should return correct player")
    public void withCurrentPlayer_should_return_correct_player(){
        setup.withStartingPlayer(setup.players.get(1));
        assertEquals(setup.currentPlayer, setup.players.get(1), "Match should start with first player in playerList");
    }

    @Test
    @DisplayName("withPlayers should return correct player amount")
    public void withPlayers_should_return_correct_player_amount (){
        setup.withPlayers(10).build();
        assertEquals(setup.players.size(),10, "withPlayers should return 10 players");
    }

    @Test
    @DisplayName("When negative playercount value is given, players list should be empty")
    public void given_negative_playercount_should_not_set_players_list(){
        setup.withPlayers(-1).build();
        assertTrue(setup.players.isEmpty(), "Players list should be empty");
    }

    @Test
    @DisplayName("Player Loadouts should be empty")
    public void if_withCards_was_not_called_withPlayers_should_return_players_with_empty_loadouts(){
        setup.withPlayers(1);
        int amount = setup.players.get(0).getLoadout().getDiscardPile().size()
                + setup.players.get(1).getLoadout().getDrawPile().size()
                + setup.players.get(2).getLoadout().getHand().size();
        assertEquals(0, amount, "Card amount in loadout should be 0");

    }




}
