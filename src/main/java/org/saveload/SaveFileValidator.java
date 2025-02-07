package org.saveload;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import org.model.matchConfig.Match;
import org.model.matchConfig.Setup;


import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Array;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

public class SaveFileValidator {

    boolean validate(File saveData)
    {
        if(!saveData.exists())
        {
            return false;
        }
        if(fileIsNotJSON(saveData.toString()))
        {
            return false;
        }
        if(isNotValidJSON(saveData))
        {
            return false;
        }
        if(isNotAValidMatch(saveData))
        {
            return false;
        }

        return true;
    }

    private boolean fileIsNotJSON(String fileName)
    {
        return !(fileName.endsWith(".json"));
    }

    private boolean isNotValidJSON(File file)
    {
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            JsonElement jsonElement = JsonParser.parseReader(reader);

        } catch (IOException | JsonSyntaxException e)
        {
            return true;
        }
        return false;
    }

    private boolean isNotAValidMatch(File file)
    {

        SlotSave slotSave = new SlotSave();
        Match match = new Setup().withDevSave().build().getMatch();
        JsonElement jsonElement = slotSave.getGson().toJsonTree(match);
        JsonObject referenceObj = jsonElement.getAsJsonObject();

        JsonElement element;
        JsonObject jsonObj;
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            element = JsonParser.parseReader(reader);
            jsonObj = element.getAsJsonObject();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

        Set<Map.Entry<String, JsonElement>> entries = jsonObj.entrySet();
        Set<Map.Entry<String, JsonElement>> referenceEntries = referenceObj.entrySet();

        // Prüft, ob nur Keys vorhanden sind, die zum Match gehören
        if(hasInvalidKeys(referenceEntries, entries))
        {
            return true;
        }
        // Prüft auf richtige Datentypen
        if(hasSyntaxError(jsonObj))
        {
            return true;
        }

        //Prüft Inhalt der Keys
        if(hasInvalidCurrentPlayer(jsonObj)
                || hasInvalidBoard(jsonObj)
                || hasInvalidActivePlayers(jsonObj)
                || hasInvalidPlayers(jsonObj)
                || hasInvalidCardSelection(jsonObj)
                || hasInvalidNumberOfTurns(jsonObj)
                || hasInvalidNumberOfRounds(jsonObj)
                || hasInValidMemento(jsonObj)
                || isNotRunning(jsonObj)
        ){
            return true;
        }

        return false;
    }

    private boolean hasInvalidKeys(Set<Map.Entry<String, JsonElement>> entries,
                                   Set<Map.Entry<String, JsonElement>> referenceEntries )
    {

        if(entries.size() != referenceEntries.size())
        {
            return true;
        }

        List<String> entryKeys = entries.stream()
                .map(Map.Entry::getKey)
                .toList();

        List<String> referenceKeys = referenceEntries.stream()
                .map(Map.Entry::getKey)
                .toList();

        return !(IntStream.range(0, referenceKeys.size()).allMatch(i -> entryKeys.get(i).equals(referenceKeys.get(i))));
    }

    private boolean hasSyntaxError(JsonObject obj) {
        SlotSave slotSave = new SlotSave();
        try
        {
            slotSave.deserialize(obj.getAsJsonObject());
        } catch (JsonSyntaxException e)
        {
            return true;
        }
        return false;
    }

    private boolean hasInvalidCurrentPlayer(JsonObject obj)
    {
        JsonObject currentPlayerObj = obj.getAsJsonObject("currentPlayer");
        JsonElement currentPlayerId = currentPlayerObj.get("playerID");
        JsonArray activePlayers = obj.get("activePlayers").getAsJsonArray();
        JsonArray players = obj.get("players").getAsJsonArray();
        if(!activePlayers.contains(currentPlayerId))
        {
            return true;
        }
        /*
        for(JsonElement player : players){
            if(currentPlayerId.equals(player.getAsJsonObject().get("playerID"))){
                return true;
            }
        }
        */

        // in Active Muss - auch In Players
        return false;
    }

    private boolean hasInvalidBoard(JsonObject obj)
    {
        return false;
    }

    private boolean hasInvalidActivePlayers(JsonObject obj)
    {
        return false;
    }

    private boolean hasInvalidPlayers(JsonObject obj)
    {
        return false;
    }

    private boolean hasInvalidCardSelection(JsonObject obj)
    {
        return false;
    }

    private boolean hasInvalidNumberOfTurns(JsonObject obj)
    {
        int fileTurns = obj.get("numberTurns").getAsInt();
        int activePlayers = obj.get("activePlayers").getAsJsonArray().size();
        return fileTurns >= activePlayers || fileTurns < 0;
    }

    private boolean hasInvalidNumberOfRounds(JsonObject obj)
    {
        int fileRounds = obj.get("numberRounds").getAsInt();
        return fileRounds < 1;
    }

    private boolean hasInValidMemento(JsonObject obj)
    {
        JsonObject fileMemento = obj.get("memento").getAsJsonObject();
        String saveSlot = fileMemento.get("saveSlot").getAsString();
        return !saveSlot.equals(SlotSave.SAVE_SLOT_AUTO) && !saveSlot.equals(SlotSave.SAVE_SLOT_DEV);
    }

    private boolean isNotRunning(JsonObject obj)
    {
        boolean fileRunning = obj.get("running").getAsBoolean();
        return !fileRunning;
    }




    //playerID nicht unter active players


}
