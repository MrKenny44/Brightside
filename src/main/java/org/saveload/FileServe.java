package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import org.model.*;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Map;


public class FileServe implements Persistence {

    //TODO: Change loadout to match, adapter für alle klassen (Board (Entities?), Match (Players und co))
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

    public static void main(String[] args) {



        Match match = new Setup().build();
        Player player = match.getCurrentPlayer();
        FileServe fileServe = new FileServe();

        //Coordinates sind in einer Hashmap gespeichert. Auf den Coordinate Adapter wird nicht zugegriffen
        //Lösungsansatz: Hashmap zu array/Liste umschreiben, Coordinate dementsprechend anpassen

        Coordinate coord = new Coordinate(1, 2);
        System.out.println(fileServe.gson.toJson(coord));

        JsonElement jsonElement = fileServe.serialize(match);
        fileServe.save("Testsave.json", match);
        System.out.println(jsonElement.toString());

        //Match pldeser = fileServe.deserialize(jsonElement);
        //System.out.println(player.getPlayerID());
    }

    @Override
    public JsonElement serialize(Match match) {
        return gson.toJsonTree(match);
    }

    @Override
    public Match deserialize(JsonElement jsonElement) {
        return gson.fromJson(jsonElement, Match.class);
    }

    @Override
    public boolean save(String fileName, Match match){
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
            System.out.println("Datei gespeichert: " + file.getAbsolutePath());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public Loadout load(){
        return null;
    }


    @Override
    public boolean delete(Match match) {
        return false;
    }

}
