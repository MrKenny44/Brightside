package org.saveload;

import com.google.gson.JsonElement;
import org.model.Match;

public class Memento {

    //JsonElement matchState;

    public void saveState(Match match) {
        FileServe fileServe = new FileServe();
        //matchState = fileServe.serialize(match);
        fileServe.save(FileServe.SAVE_SLOT_AUTO, match);
    }

    public Match restoreState() {
        /*if(matchState == null) {
            return null;
        }*/
        FileServe fileServe = new FileServe();
        Match match = fileServe.load(FileServe.SAVE_SLOT_AUTO);
        //matchState = null;
        return match;
    }
}
