package org.saveload;

import com.google.gson.JsonElement;
import org.model.Loadout;
import org.model.Match;

public interface Persistence {

  JsonElement serialize(Match match);

  Match deserialize(JsonElement jsonElement);

  public boolean save(String fileName, Match match);

  public Match load(String fileName);

  public boolean delete(String fileName);

}
