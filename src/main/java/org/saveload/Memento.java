package org.saveload;

import com.google.gson.JsonElement;
import org.model.Match;

public class Memento {

    JsonElement matchState;

    public void saveState(Match match) {
        FileServe fileServe = new FileServe();
        matchState = fileServe.serialize(match);
    }



}
