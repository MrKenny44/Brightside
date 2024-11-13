package org.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.model.cards.*;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MatchBuilderTest {

    private MatchBuilder matchBuilder;
    private List<Card> cards;

    @BeforeEach
    public void setUp() {
        matchBuilder = new MatchBuilder();
        cards = new ArrayList<>();
        cards.add(new RamCard());
        cards.add(new BroadsideCard());
        cards.add(new ForwardCard());
        cards.add(new HookCard());
        cards.add(new LayMinesCard());
        cards.add(new ManeuverCard());
        cards.add(new SteerCard());
    }


    @Test
    @DisplayName("withBoard should return correct Board size")
    public void withBoard_should_return_correct_board_size(){
        matchBuilder.withBoard(3,5).build();
        //Unsauberer Test, muss ggf. angepasst werden wenn Board.java sich ändert
        assertEquals(3, matchBuilder.board.width, "Board width should be 3");
        assertEquals(5, matchBuilder.board.length, "Board length should be 5");
    }

    @Test
    @DisplayName("withCurrentPlayer should return correct player")
    public void withCurrentPlayer_should_return_correct_player(){
        matchBuilder.withCurrentPlayer();
        assertEquals(matchBuilder.currentPlayer, matchBuilder.players.get(0).getPlayerID(), "Match should start with first player in playerList");
    }

    @Test
    @DisplayName("withPlayers should return correct player amount")
    public void withPlayers_should_return_correct_player_amount (){
        matchBuilder.withPlayers(10).build();
        assertEquals(matchBuilder.players.size(),10, "withPlayers should return 10 players");
    }

    @Test
    @DisplayName("When negative playercount value is given, players list should be empty")
    public void given_negative_playercount_should_not_set_players_list(){
        matchBuilder.withPlayers(-1).build();
        assertTrue(matchBuilder.players.isEmpty(), "Players list should be empty");
    }

    @Test
    @DisplayName("Player Loadouts should be empty")
    public void if_withCards_was_not_called_withPlayers_should_return_players_with_empty_loadouts(){
        matchBuilder.withPlayers(1);
        int amount = matchBuilder.players.get(0).getLoadout().getDiscardPile().size()
                + matchBuilder.players.get(1).getLoadout().getDrawPile().size()
                + matchBuilder.players.get(2).getLoadout().getHand().size();
        assertEquals(0, amount, "Card amount in loadout should be 0");

    }




}
