package org.saveload;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;


import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class SaveFileValidator {

    public boolean validate(File saveData)
    {
        if(!saveData.exists())
        {
            System.out.println("File does not exist");
            return false;
        }
        if(fileIsNotJSONFormat(saveData.toString()))
        {
            System.out.println("File is not JSON format");
            return false;
        }
        if(isNotValidJSON(saveData))
        {
            System.out.println("File is not valid JSON format");
            return false;
        }
        if(!isValidMatch(saveData))
        {
            System.out.println("MAAAATCH");
            return false;
        }
        return true;
    }

    private boolean fileIsNotJSONFormat(String fileName)
    {
        return !(fileName.endsWith(".json"));
    }

    private boolean isNotValidJSON(File file)
    {
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            JsonElement element = JsonParser.parseReader(reader);
            element.getAsJsonObject();
        } catch (IOException | JsonSyntaxException e)
        {
            return true;
        }
        return false;
    }

    private boolean isValidMatch(File file)
    {
        try (JsonReader reader = new JsonReader(new FileReader(file)))
        {
            JsonElement element = JsonParser.parseReader(reader);
            JsonObject jsonObj = element.getAsJsonObject();
            JsonElement hash = jsonObj.remove("hash");
            if(hash == null) {
                return false;
            }
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            String fileJson = gson.toJson(jsonObj);
            SHA256 sha256 = new SHA256();
            return sha256.verifyHash(fileJson, hash.getAsString());
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

}
