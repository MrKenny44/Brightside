package org.model.model.match;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SetupTest {

    Setup setup;
    List<Card> cards;

    @BeforeEach
    public void setUp() {
        setup = new Setup();
        cards = new ArrayList<>();
        cards.add(new BroadsideLeft());
        cards.add(new Ram());
        cards.add(new ForwardOne());
        cards.add(new Maneuver());
        cards.add(new Hook());
    }


    @Test
    public void withBoard_should_return_correct_board_size()
    {
        setup.withBoard(5,8);
        assertEquals(8, setup.board.maxProgress());
        assertEquals(5, setup.board.maxLane());
    }

    @Test
    public void withCurrentPlayer_should_return_correct_player()
    {
        setup.withStartingPlayer(setup.players.get(1));
        assertEquals(setup.currentPlayer, setup.players.get(1));
    }

    @Test
    public void withPlayers_should_return_correct_player_amount ()
    {
        setup.withPlayers(3).build();
        assertEquals(setup.players.size(),3);
    }

    @Test
    public void withCards_should_return_correct_card_set()
    {
        setup.withCards(cards);
        assertEquals(5, setup.players.getFirst().getLoadout().getDiscardPile().size()
                + setup.players.getFirst().getLoadout().getHand().size()
                + setup.players.getFirst().getLoadout().getDrawPile().size());
        assertEquals(BroadsideLeft.class, cards.get(0).getClass());
        assertEquals(Ram.class, cards.get(1).getClass());
        assertEquals(ForwardOne.class, cards.get(2).getClass());
        assertEquals(Maneuver.class, cards.get(3).getClass());
        assertEquals(Hook.class, cards.get(4).getClass());
    }

    @Test
    public void given_negative_playercount_should_create_default_playerlist()
    {
        setup.withPlayers(-1).build();
        assertEquals(setup.board.maxLane(), setup.players.size());
    }

    @Test
    public void not_explicitly_calling_loadout_build()
    {
        setup.build();
        int loadoutSize = setup.currentPlayer.getLoadout().getDiscardPile().size()
                + setup.currentPlayer.getLoadout().getDrawPile().size()
                + setup.currentPlayer.getLoadout().getDiscardPile().size()
                + setup.currentPlayer.getLoadout().getHand().size();
        assertEquals(12, loadoutSize);
    }

    @Test
    public void building_with_more_players_than_board_lanes_should_set_player_amount_equal_to_board_lanes()
    {
        setup.withPlayers(100).withBoard(5,10).build();
        assertEquals(5, setup.players.size());
    }

    @Test
    public void building_with_transcription_should_initialize_transcription()
    {
        Match match = setup.build().getMatch();
        assertNotNull(match.getTranscript());
    }

    @Test
    public void board_with_maxLane_smaller_than_minimum_should_set_minimum()
    {
        int maxLane = 1;
        int maxProgress = 10;
        Match match = setup.withBoard(maxLane,maxProgress).build().getMatch();
        assertEquals(match.getBoard().maxLane(), Setup.minimumBoardLane);
        assertEquals(match.getBoard().maxProgress(), maxProgress);
    }

    @Test
    public void board_with_maxProgress_smaller_than_minimum_should_set_minimum()
    {
        int maxLane = 10;
        int maxProgress = 1;
        Match match = setup.withBoard(maxLane,maxProgress).build().getMatch();
        assertEquals(match.getBoard().maxLane(), maxLane);
        assertEquals(match.getBoard().maxProgress(), Setup.minimumBoardProgress);
    }

    @Test
    public void multiple_calls_of_with_players_should_set_amount_of_last_call()
    {
        Match match = setup.withPlayers(3).withPlayers(4).build().getMatch();
        assertEquals(4, match.getPlayers().size());
    }

    @Test
    public void multiple_calls_of_with_cards_should_set_last_call()
    {
        List<Card> cards1= List.of(new BroadsideLeft(), new Ram(), new ForwardOne(), new Maneuver(), new Hook());
        List<Card> cards2= List.of(new Steer(), new ForwardOne());
        Match match = setup.withCards(cards1).withCards(cards2).build().getMatch();
        assertEquals(cards2, match.getCardSelection());
    }

    @Test
    public void multiple_calls_of_with_starting_player_should_set_last_call()
    {
        Match match = setup.withStartingPlayer(setup.players.get(1)).withStartingPlayer(setup.players.get(2)).build().getMatch();
        assertEquals(setup.players.get(2).getPlayerID(), match.getCurrentPlayer());
    }

    @Test
    public void multiple_calls_of_with_board_should_set_last_call()
    {
        Match match = setup.withBoard(7,20).withBoard(5,8).build().getMatch();
        assertEquals(5, match.getBoard().maxLane());
        assertEquals(8, match.getBoard().maxProgress());
    }

}
