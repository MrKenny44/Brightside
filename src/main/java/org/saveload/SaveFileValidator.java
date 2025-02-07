package org.saveload;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonReader;
import org.model.matchConfig.Match;
import org.model.matchConfig.Setup;


import java.io.File;
import java.io.FileReader;
import java.io.IOException;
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
        if(!fileIsJSON(saveData.toString()))
        {
            return false;
        }
        if(!isValidJSON(saveData))
        {
            return false;
        }
        if(!isValidMatch(saveData))
        {
            return false;
        }

        return true;
    }

    private boolean fileIsJSON(String fileName)
    {
        return fileName.endsWith(".json");
    }

    private boolean isValidJSON(File file)
    {
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            return jsonElement.isJsonObject();
        } catch (IOException | JsonSyntaxException e)
        {
            return false;
        }
    }

    private boolean isValidMatch(File file)
    {

        SlotSave slotSave = new SlotSave();
        Match match = new Setup().withDevSave().build().getMatch();
        JsonElement jsonElement = slotSave.getGson().toJsonTree(match);
        JsonObject referenceObj = jsonElement.getAsJsonObject();

        JsonObject jsonObj;
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            JsonElement element = JsonParser.parseReader(reader);
            jsonObj = element.getAsJsonObject();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

        Set<Map.Entry<String, JsonElement>> entries = jsonObj.entrySet();
        Set<Map.Entry<String, JsonElement>> referenceEntries = referenceObj.entrySet();

        System.out.println(entries);
        System.out.println(referenceEntries);
        if(!hasValidKeys(referenceEntries, entries))
        {
            return false;
        }
        return true;
    }

    private boolean hasValidKeys(Set<Map.Entry<String, JsonElement>> entries,
                                 Set<Map.Entry<String, JsonElement>> referenceEntries )
    {

        if(entries.size() != referenceEntries.size())
        {
            return false;
        }

        List<String> entryKeys = entries.stream()
                .map(Map.Entry::getKey)
                .toList();

        List<String> referenceKeys = referenceEntries.stream()
                .map(Map.Entry::getKey)
                .toList();

        return IntStream.range(0, referenceKeys.size()).allMatch(i -> entryKeys.get(i).equals(referenceKeys.get(i)));
    }



    //playerID nicht unter active players


}
