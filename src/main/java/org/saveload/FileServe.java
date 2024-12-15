package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import org.model.Loadout;
import org.model.Match;

import org.model.Setup;
import org.model.cards.Card;


public class FileServe implements Persistence {

    //TODO: Change loadout to match, adapter für alle klassen (Board (Entities?), Match (Players und co))

    public static void main(String[] args) {
        Match match = new Setup().build();
        Loadout loadout = match.getCurrentPlayer().getLoadout();
        FileServe fileServe = new FileServe();

        fileServe.save(loadout);
        loadout = fileServe.load();
        System.out.println(loadout.getHand().getFirst());
        fileServe.save(loadout);
    }

    @Override
    public JsonElement serialize(Loadout loadout) {
        Gson gson = new GsonBuilder().registerTypeAdapter(Card.class, new CardAdapter()).create();
        JsonElement loadoutJson = gson.toJsonTree(loadout);
        return loadoutJson;
    }

    @Override
    public Loadout deserialize(JsonElement jsonElement) {
        Gson gson = new GsonBuilder().registerTypeAdapter(Card.class, new CardAdapter()).create();
        return gson.fromJson(jsonElement, Loadout.class);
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
