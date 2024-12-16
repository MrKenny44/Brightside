package org.saveload;

import com.google.gson.*;
import org.model.Coordinate;
import org.model.entities.Entity;

import java.lang.reflect.Type;

public class CoordinateAdapter implements JsonSerializer<Coordinate>, JsonDeserializer<Coordinate> {
    

    @Override
    public JsonElement serialize(Coordinate coordinate, Type type, JsonSerializationContext context) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("lane", coordinate.lane());
        System.out.println("LANE: " + coordinate.lane());
        jsonObject.addProperty("progress", coordinate.progress());
        return jsonObject;
    }

    @Override
    public Coordinate deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        int lane = jsonObject.get("lane").getAsInt();
        int progress = jsonObject.get("progress").getAsInt();
        return new Coordinate(lane, progress);
    }
}
