package org.saveload;

import com.google.gson.*;
import org.model.Player;
import org.model.cards.*;
import org.model.entities.*;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EntityAdapter  implements JsonSerializer<Entity>, JsonDeserializer<Entity> {

    private static final Map<String, Class<? extends Entity>> registry = getEntityRegistry();

    @Override
    public JsonElement serialize(Entity entity, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("entity", entity.identifier());
        if(entity.isShip()) {
            jsonObject.addProperty("playerID", ((Ship)entity).playerID());
        }
        return jsonObject;
    }

    @Override
    public Entity deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        String entity = jsonObject.get("entity").getAsString();

        Class<? extends Entity> entityClass = registry.get(entity);
        if (entityClass == null) {
            throw new JsonParseException("Unknown entity type: " + entity);
        }
        return jsonDeserializationContext.deserialize(jsonElement, entityClass);
    }

    public static Map<String, Class<? extends Entity>> getEntityRegistry() {
        Map<String, Class<? extends Entity>> registry = new HashMap<>();

        registry.put(Entity.mine, Mine.class);
        registry.put(Entity.rock, Rock.class);
        registry.put(Entity.ship, Ship.class);

        return registry;
    }
}
