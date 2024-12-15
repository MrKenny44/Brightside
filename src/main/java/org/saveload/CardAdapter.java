package org.saveload;

import com.google.gson.*;
import org.model.cards.*;
import org.model.cards.Card;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class CardAdapter implements JsonSerializer<Card>, JsonDeserializer<Card> {

    private static final Map<String, Class<? extends Card>> registry = getCardRegistry();


    @Override
    public JsonElement serialize(Card card, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("card", card.identifier());
        return jsonObject;
    }


    @Override
    public Card deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        String card = jsonObject.get("card").getAsString();

        Class<? extends Card> cardClass = registry.get(card);
        if (cardClass == null) {
            throw new JsonParseException("Unknown card type: " + card);
        }
        return jsonDeserializationContext.deserialize(jsonElement, cardClass);
    }

    private static Map<String, Class<? extends Card>> getCardRegistry() {
        Map<String, Class<? extends Card>> registry = new HashMap<>();

        registry.put(Card.broadsideLeft, BroadsideLeft.class);
        registry.put(Card.broadsideRight, BroadsideRight.class);
        registry.put(Card.hook, Hook.class);
        registry.put(Card.ram, Ram.class);
        registry.put(Card.forwardOne, ForwardOne.class);
        registry.put(Card.forwardTwo, ForwardTwo.class);
        registry.put(Card.steer, Steer.class);
        registry.put(Card.maneuver, Maneuver.class);
        registry.put(Card.layMines, LayMines.class);

        return registry;
    }


}
