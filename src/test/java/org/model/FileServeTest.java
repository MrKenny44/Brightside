package org.model;

import com.google.gson.JsonElement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.Card;
import org.saveload.FileServe;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class FileServeTest {
    FileServe fileServe;
    Match match;

    @BeforeEach
    void setUp() {
        match = new Setup().build();
        fileServe = new FileServe();
    }

    @Test
    void current_player_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        assertEquals(match.getCurrentPlayer().getPlayerID(), deserialized.getCurrentPlayer().getPlayerID());
    }

    @Test
    void player_list_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        List<Integer> playerIDsBefore = match.getPlayers()
                .stream()
                .map(Player::getPlayerID)
                .collect(Collectors.toList());
        List<Integer> playerIDsAfter = deserialized.getPlayers()
                .stream()
                .map(Player::getPlayerID)
                .collect(Collectors.toList());
        assertEquals(playerIDsBefore, playerIDsAfter);
    }

    @Test
    void numberTurns_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        assertEquals(match.getNumberTurns(), deserialized.getNumberTurns());
    }

    @Test
    void numberRounds_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        assertEquals(match.getNumberRounds(), deserialized.getNumberRounds());
    }

    @Test
    void board_entities_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        HashMap<Coordinate, String> entitiesBefore = new HashMap<>();
        for (Coordinate c : match.getBoard().boardLayout.keySet()) {
            entitiesBefore.put(c, match.getBoard().boardLayout.get(c).identifier());
        }
        HashMap<Coordinate, String> entitiesAfter = new HashMap<>();
        for (Coordinate c : deserialized.getBoard().boardLayout.keySet()) {
            entitiesAfter.put(c, deserialized.getBoard().boardLayout.get(c).identifier());
        }
        assertEquals(entitiesBefore, entitiesAfter);
    }

    @Test
    void board_maxLanes_and_maxProgress_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        assertEquals(match.getBoard().maxLane, deserialized.getBoard().maxLane);
        assertEquals(match.getBoard().maxProgress, deserialized.getBoard().maxProgress);
    }

    @Test
    void current_player_loadouts_should_stay_the_same_after_serializing_and_deserializing() {
        JsonElement serialized = fileServe.serialize(match);
        Match deserialized = fileServe.deserialize(serialized);
        List<String> handBefore = match.getCurrentPlayer().getLoadout().getHand()
                .stream()
                .map(Card::identifier)
                .toList();
        List<String> drawPileBefore = match.getCurrentPlayer().getLoadout().getDrawPile()
                .stream()
                .map(Card::identifier)
                .toList();
        List<String> discardPileBefore = match.getCurrentPlayer().getLoadout().getDiscardPile()
                .stream()
                .map(Card::identifier)
                .toList();
        List<String> handAfter = deserialized.getCurrentPlayer().getLoadout().getHand()
                .stream()
                .map(Card::identifier)
                .toList();
        List<String> drawPileAfter = deserialized.getCurrentPlayer().getLoadout().getDrawPile()
                .stream()
                .map(Card::identifier)
                .toList();
        List<String> discardPileAfter  = deserialized.getCurrentPlayer().getLoadout().getDiscardPile()
                .stream()
                .map(Card::identifier)
                .toList();
        assertEquals(handBefore, handAfter);
        assertEquals(drawPileBefore, drawPileAfter);
        assertEquals(discardPileBefore, discardPileAfter);
    }
}
