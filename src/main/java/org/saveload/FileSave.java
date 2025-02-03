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

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class FileSave  implements Persistence{

    private final Gson gson;

    public FileSave() {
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
    public boolean save(String path, Match match) {
        JsonElement matchJson = serialize(match);
        if (!path.toLowerCase().endsWith(".json")) {
            path += ".json";
        }
        File fileToSave = new File(path);
        try (FileWriter writer = new FileWriter(fileToSave)) {
            writer.write(gson.toJson(matchJson));
            System.out.println("Datei gespeichert: " + fileToSave.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Fehler beim Speichern: " + e.getMessage());
            return false;
        }
        return true;
    }

    @Override
    public Match load(String path) {
        Match match;
        try {
            File file = new File(path);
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
    public boolean delete(String identifier) {
        return false;
    }
    */

}
