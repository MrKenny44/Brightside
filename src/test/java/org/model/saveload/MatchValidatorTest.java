package org.model.saveload;

import com.google.gson.JsonArray;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.cards.BroadsideLeft;
import org.model.cards.Card;
import org.model.cards.Ram;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.saveload.MatchValidator;
import org.saveload.SlotSave;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MatchValidatorTest {

    MatchValidator validator;
    Match match;

    @BeforeEach
    public void setUp()
    {
        validator = new MatchValidator();
        match = new Setup().withRockSpawner(new InactiveRockSpawner()).build().getMatch();
    }

    @Test
    public void if_currentPlayer_is_active_validate_should_return_true()
    {
        assertTrue(validator.validate(match));
    }

    @Test
    public void if_currentPlayer_is_not_in_actives_validate_should_return_false()
    {
        int player;
        do
        {
            player = (int)(Math.random() * 5000 + 10);
        } while (match.getActivePlayers().contains(player));

        match.setCurrentPlayer(player);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_currentPlayer_is_null_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        jsonObject.add("currentPlayer", JsonNull.INSTANCE);
    }

    @Test
    public void if_currentPlayer_is_in_players_list_validate_should_return_true()
    {
        assertTrue(validator.validate(match));
    }

    @Test
    public void if_currentPlayer_is_not_in_players_list_validate_should_return_false()
    {
        match.getPlayers().remove(match.findPlayerInActives(match.getCurrentPlayer()));
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_board_is_null_validate_should_return_false()
    {
        match.setBoard(null);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_board_maxProgress_is_smaller_than_minimumProgress_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonObject delegateData = jsonObject.getAsJsonObject("board")
                .getAsJsonObject("DATA")
                .getAsJsonObject("delegate")
                .getAsJsonObject("DATA");
        delegateData.addProperty("maxProgress", 1);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_board_maxLane_is_smaller_than_minimumLane_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonObject delegateData = jsonObject.getAsJsonObject("board")
                .getAsJsonObject("DATA")
                .getAsJsonObject("delegate")
                .getAsJsonObject("DATA");
        delegateData.addProperty("maxLane", 1);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_boardLayout_is_empty_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonObject delegateData = jsonObject.getAsJsonObject("board")
                .getAsJsonObject("DATA")
                .getAsJsonObject("delegate")
                .getAsJsonObject("DATA");
        delegateData.add("boardLayout", new JsonObject());
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_boardLayout_is_null_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonObject delegateData = jsonObject.getAsJsonObject("board")
                .getAsJsonObject("DATA")
                .getAsJsonObject("delegate")
                .getAsJsonObject("DATA");
        delegateData.add("boardLayout", JsonNull.INSTANCE);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_player_is_not_active_and_not_in_winners_validate_should_return_false()
    {
        match.getActivePlayers().removeLast();
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_player_is_active_and_in_winners_validate_should_return_false()
    {
        int winner = match.getCurrentPlayer();
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonObject delegateData = jsonObject.getAsJsonObject("board")
                .getAsJsonObject("DATA")
                .getAsJsonObject("delegate")
                .getAsJsonObject("DATA");
        JsonArray winners = new JsonArray();
        winners.add(winner);
        delegateData.add("winners", winners);
        winners.add(winner);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_player_has_won_and_is_still_active_validate_should_return_false()
    {
        int winner = match.getCurrentPlayer();
        match.executeMove(new ForwardMove(match.getBoard().maxProgress()));
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        JsonArray activePlayers = jsonObject.getAsJsonArray("activePlayers");
        activePlayers.add(winner);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_autosaving_is_null_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        jsonObject.add("autoSaving", null);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_match_is_not_running_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        jsonObject.addProperty("running", false);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_running_is_null_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        jsonObject.add("running", JsonNull.INSTANCE);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_numberTurns_is_smaller_than_zero_validate_should_return_false()
    {
        match.setNumberTurns(-1);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_numberTurns_is_not_equals_to_current_player_index_validate_should_return_false()
    {
        match.setNumberTurns(match.getActivePlayers().indexOf(match.getCurrentPlayer())+1);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_numberTurns_is_greater_than_active_player_amount_validate_should_return_false()
    {
        match.setNumberTurns(match.getActivePlayers().size());
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_numberRounds_smaller_than_one_validate_should_return_false()
    {
        match.setNumberRounds(0);
        assertFalse(validator.validate(match));
        match.setNumberRounds(-1);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_numberRounds_is_null_validate_should_return_false()
    {
        SlotSave slotSave = new SlotSave();
        String matchJSON = slotSave.serialize(match);
        JsonObject jsonObject = JsonParser.parseString(matchJSON).getAsJsonObject();
        jsonObject.add("numberRounds", JsonNull.INSTANCE);
        match = slotSave.deserialize(jsonObject);
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_cardselection_amount_is_not_equal_to_loadout_amount_validate_should_return_false()
    {
        match.setCardSelection(List.of(new BroadsideLeft(), new Ram()));
        assertFalse(validator.validate(match));
    }

    @Test
    public void if_cardselection_cards_are_not_equal_to_loadouts_validate_should_return_false()
    {
        List<Card> cards = new ArrayList<>();
        for (int i = 0; i < match.getCardSelection().size()-1; i++) {
            cards.add(match.getCardSelection().get(i));
        }
        cards.add(match.getCardSelection().getFirst());
        match.setCardSelection(cards);
        assertFalse(validator.validate(match));
    }

}
