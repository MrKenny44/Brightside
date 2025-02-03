package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.model.*;
import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.*;
import java.util.Random;


public class FileServe implements Persistence {

    public static final String SAVE_SLOT_AUTO = "autosave.json";
    public static final String SAVE_SLOT_1 = "saveSlot1.json";
    public static final String SAVE_SLOT_2 = "saveSlot2.json";
    public static final String SAVE_SLOT_3 = "saveSlot3.json";
    public static final String SAVE_SLOT_4 = "saveSlot4.json";
    public static final String SAVE_SLOT_5 = "saveSlot5.json";
    public static final String SAVE_SLOT_DEV = "saveSlotDev.json";
    private static final String SAVE_FOLDER = "src/savefiles";
    private final Gson gson;

    public FileServe() {
        gson = new GsonBuilder()
                .enableComplexMapKeySerialization()
                .setPrettyPrinting()
                .registerTypeAdapter(Card.class, new CardAdapter())
                .registerTypeAdapter(Entity.class, new EntityAdapter())
                .registerTypeAdapter(Coordinate.class, new CoordinateAdapter())
                .create();
    }

    public JsonElement serialize(Match match) {
        return gson.toJsonTree(match);
    }

    public Match deserialize(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Match.class);
    }

    @Override
    public boolean save(String identifier, Match match) {
        return false;
    }

    @Override
    public Match load(String identifier) {
        return null;
    }

    @Override
    public boolean delete(String identifier) {
        return false;
    }

    /*
    @Override
    public boolean save(String fileName, Match match) {
        JsonElement matchJson = serialize(match);
        try {
            File directory = new File(SAVE_FOLDER);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File file = new File(SAVE_FOLDER, fileName);
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(gson.toJson(matchJson));
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Match load(String fileName) {
        Match match;
        try {
            File file = new File(SAVE_FOLDER, fileName);
            try (JsonReader reader = new JsonReader(new FileReader(file))) {
                JsonElement jsonElement = JsonParser.parseReader(reader);
                match = deserialize(jsonElement);
                match.getBoard().random = new Random();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return match;
    }

    @Override
    public boolean delete(String fileName) {
        try {
            File directory = new File(SAVE_FOLDER);
            if (!directory.exists()) {
                throw new FileNotFoundException();
            }
            File file = new File(SAVE_FOLDER, fileName);
            return file.delete();
        } catch (IOException e) {
           return false;
        }
    }
*/
}
