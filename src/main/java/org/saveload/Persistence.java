package org.saveload;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.model.Loadout;
import org.model.Match;
import org.model.Player;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public interface Persistence {
  
  // start attributes
  // end attributes

  JsonElement serialize(Match match);

  Match deserialize(JsonElement jsonElement);

  // start methods
  public boolean save(String fileName, Match match);

  public Loadout load();

  public boolean delete(Match match);

  // end methods
} // end of Repo
