package org.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.controller.MatchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.model.cards.Card;
import org.saveload.FileServe;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/*
public class FileServeTest {
    FileServe fileServe;
    Loadout loadout;

    @BeforeEach
    void setUp() {
        Match match = new Setup().build();
        loadout = match.getCurrentPlayer().getLoadout();
        fileServe = new FileServe();
    }

    @Test
    void serialize_loadout_should_contain_correct_first_card_in_hand_of_starting_player() {
        JsonElement serialized = fileServe.serialize(loadout);
        JsonArray handArray = serialized.getAsJsonObject().getAsJsonArray("hand");
        JsonObject firstCard = handArray.get(0).getAsJsonObject();
        String cardIdentifier = firstCard.get("card").getAsString();
        assertEquals(loadout.getHand().getFirst().identifier(), cardIdentifier);
    }

    @Test
    void loadout_should_not_change_when_serialized_and_deserialized() {
        JsonElement serialized = fileServe.serialize(loadout);
        Loadout loadoutDeserialized = fileServe.deserialize(serialized);
        assertEquals(loadout.getHand().getFirst().identifier(), loadoutDeserialized.getHand().getFirst().identifier());
    }

}
*/