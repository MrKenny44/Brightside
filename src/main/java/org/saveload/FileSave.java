package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import org.model.board.Coordinate;
import org.model.Match;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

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
    public boolean save(String path, Match match) {
        JsonElement matchJson = serialize(match);
        try {
            File directory = new File(path);
            if (!directory.exists()) {
                directory.mkdirs();
            }

            File file = new File(path, path);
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
    public Match load(String identifier) {
        return null;
    }

    @Override
    public boolean delete(String identifier) {
        return false;
    }
}
