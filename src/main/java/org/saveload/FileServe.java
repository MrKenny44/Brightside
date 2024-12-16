package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import org.model.Loadout;
import org.model.Match;

import org.model.Player;
import org.model.Setup;
import org.model.cards.Card;


public class FileServe implements Persistence {

    //TODO: Change loadout to match, adapter für alle klassen (Board (Entities?), Match (Players und co))

    public static void main(String[] args) {
        Match match = new Setup().build();
        Player player = match.getCurrentPlayer();
        FileServe fileServe = new FileServe();

        JsonElement jsonElement = fileServe.serialize(match);
        System.out.println(jsonElement.toString());

        Match pldeser = fileServe.deserialize(jsonElement);
        System.out.println(player.getPlayerID());
    }

    @Override
    public JsonElement serialize(Match match) {
        Gson gson = new GsonBuilder().registerTypeAdapter(Card.class, new CardAdapter()).create();
        return gson.toJsonTree(match);
    }

    @Override
    public Match deserialize(JsonElement jsonElement) {
        Gson gson = new GsonBuilder().registerTypeAdapter(Card.class, new CardAdapter()).create();
        return gson.fromJson(jsonElement, Match.class);
    }

    @Override
    public boolean save(Loadout loadout){
        return false;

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
