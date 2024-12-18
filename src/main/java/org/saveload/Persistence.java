package org.saveload;

import com.google.gson.JsonElement;
import org.model.Loadout;
import org.model.Match;

public interface Persistence {

  public boolean save(String identifier, Match match);

  public Match load(String identifier);

  public boolean delete(String identifier);

}
