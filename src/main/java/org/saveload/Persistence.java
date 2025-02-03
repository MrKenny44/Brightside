package org.saveload;

import org.model.Match;

public interface Persistence {

  boolean save(String identifier, Match match);

  Match load(String identifier);

  boolean delete(String identifier);

}
