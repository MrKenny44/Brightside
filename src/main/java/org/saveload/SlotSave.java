package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.controller.MatchController;
import org.model.*;
import org.model.board.Coordinate;
import org.model.board.RockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.*;

/**
 * Part of <strong>Dependency Injection Desgin Pattern</strong>.
 * Concrete Implementation of Persistence Interface, that provides methods for saving and loading matches,
 * that operate on given saving slots.
 * This class uses the Gson Library to serialize and store instances of matches in JSON format.
 */
public class SlotSave implements Persistence {

    public static final String SAVE_SLOT_AUTO = "autosave.json";
    public static final String SAVE_SLOT_1 = "saveSlot1.json";
    public static final String SAVE_SLOT_2 = "saveSlot2.json";
    public static final String SAVE_SLOT_3 = "saveSlot3.json";
    public static final String SAVE_SLOT_4 = "saveSlot4.json";
    public static final String SAVE_SLOT_5 = "saveSlot5.json";
    public static final String SAVE_SLOT_DEV = "saveSlotDev.json";
    private static final String SAVE_FOLDER = "src/savefiles";
    private final Gson gson;

    public SlotSave() {
        gson = getGson();
    }

    public String serialize(Match match) {
        return gson.toJson(match, Match.class);
    }

    public Match deserialize(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Match.class);
    }


    /**
     * Store JSON of match on saving slot.
     * @param slot selected save slot
     * @param match match that is to be saved
     * @return true, if match is successfully saved.
     */
    @Override
    public boolean save(String slot, Match match) {
        if(!match.isRunning()){
            System.err.println("Match is not running. Cant save finished match.");
            return false;
        }
        String matchJson = serialize(match);
        try {
            File directory = new File(SAVE_FOLDER);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File file = new File(SAVE_FOLDER, slot);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(matchJson);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Load match from save slot.
     * @param slot selected save slot
     * @return Match, converted from JSON format.
     */
    @Override
    public Match load(String slot) {
        Match match;
        try {
            File file = new File(SAVE_FOLDER, slot);
            try (JsonReader reader = new JsonReader(new FileReader(file))) {
                JsonElement jsonElement = JsonParser.parseReader(reader);
                match = deserialize(jsonElement);
                match.getMemento().saveState(match);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return match;
    }

    /**
     * Delete match from save slot.
     * @param slot selected save slot
     * @return true, if match is successfully deleted.
     */
    public boolean delete(String slot) {
        try {
            File directory = new File(SAVE_FOLDER);
            if (!directory.exists()) {
                throw new FileNotFoundException();
            }
            File file = new File(SAVE_FOLDER, slot);
            return file.delete();
        } catch (IOException e) {
           return false;
        }
    }

}
