package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.model.board.Coordinate;
import org.model.Match;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.*;
import java.util.Random;

/**
 * Part of <strong>Dependency Injection Desgin Pattern</strong>.
 * Concrete Implementation of Persistence Interface, that provides methods for saving and loading matches,
 * that operate on individual file locations.
 * This class uses the Gson Library to serialize and store instances of matches in JSON format.
 */
public class FileSave  implements Persistence{

    private final Gson gson;

    public FileSave() {
        gson = getGson();
    }

    public JsonElement serialize(Match match) {
        return gson.toJsonTree(match);
    }

    public Match deserialize(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Match.class);
    }

    /**
     * Writes JSON of match to location of a JSON file.
     * @param path Absolute path where save file is to be stored
     * @param match Match that is to be saved
     * @return true, if match is successfully saved.
     */
    @Override
    public boolean save(String path, Match match) {
        if(!match.isRunning()){
            System.err.println("Match is not running. Cant save finished match.");
            return false;
        }
        if (!path.toLowerCase().endsWith(".json")) {
            path += ".json";
        }
        File file = new File(path);
        try (FileWriter writer = new FileWriter(file)) {
            SlotSave slotSave = new SlotSave();
            writer.write(slotSave.loadAutoSaveJson());
            return true;
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Loads Match from users save file.
     * @param path Absolute path where save file is stored.
     * @return Match, converted from JSON format.
     */
    @Override
    public Match load(String path) {
        Match match;
        try {
            File file = new File(path);
            /*SaveFileValidator validator = new SaveFileValidator();
            if(!validator.validate(file)){
                throw new RuntimeException("Savefile might be corrupted");
            }*/
            try (JsonReader reader = new JsonReader(new FileReader(file))) {
                JsonElement jsonElement = JsonParser.parseReader(reader);
                match = deserialize(jsonElement);
                //match.getMemento().saveState(match);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return match;
    }


}
