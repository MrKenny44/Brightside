package org.saveload;

import org.model.Match;

public class Memento {


    public void saveState(Match match) {
        FileServe fileServe = new FileServe();
        fileServe.save(FileServe.SAVE_SLOT_AUTO, match);
    }

    public Match restoreState() {
        FileServe fileServe = new FileServe();
        return fileServe.load(FileServe.SAVE_SLOT_AUTO);
    }
}
