package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.model.Match;
import org.model.board.RockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;

import java.io.*;

/**
 * Interface for <strong>Dependency Injection Design Pattern</strong>.
 * Used for implementing different persistent saving techniques for ongoing matches.
 * This Interface helps to abstract method calls for saving and loading. That means, the
 * same method calls can be used with different Persistence implementations.
 */
public interface Persistence {

  boolean save(String identifier, Match match);

  Match load(String identifier);

  default Gson getGson() {
      return new GsonBuilder()
              .enableComplexMapKeySerialization()
              .setPrettyPrinting()
              .registerTypeAdapter(Card.class, new PolymorphicDeSerializer<Card>())
              .registerTypeAdapter(Entity.class, new PolymorphicDeSerializer<Entity>())
              .registerTypeAdapter(RockSpawner.class, new PolymorphicDeSerializer<RockSpawner>())
              .create();
  }



}
