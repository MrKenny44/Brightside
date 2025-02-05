package org.saveload;

import org.model.Match;

/**
 * Interface for <strong>Dependency Injection Design Pattern</strong>.
 * Used for implementing different persistent saving techniques for ongoing matches.
 * This Interface helps to abstract method calls for saving and loading. That means, the
 * same method calls can be used with different Persistence implementations.
 */
public interface Persistence {

  boolean save(String identifier, Match match);

  Match load(String identifier);

}
