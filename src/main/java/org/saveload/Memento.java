package org.saveload;

import com.google.gson.JsonElement;
import org.model.Match;

public class Memento {

    JsonElement matchState;

    public void saveState(Match match) {
        FileServe fileServe = new FileServe();
        matchState = fileServe.serialize(match);
        fileServe.save("autosave.json", match);
    }

    public Match restoreState() {
        if(matchState == null) {
            return null;
        }
        FileServe fileServe = new FileServe();
        Match match = fileServe.deserialize(matchState);
        matchState = null;
        return match;
    }
}
