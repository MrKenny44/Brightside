package org.saveload;

import org.model.Match;

/**
 * This class is used to implement the <strong>Memento Design Pattern</strong>, which is used
 * to save and restore a previous state of the Match.
 * In this case, memento is exclusively used to store the Match state at the beginning of each player turn.
 * That allows the player to take back all of his moves at any given time regarding his turn and start it from the beginning.
 */
public class Memento {

    /**
     * Saves match state in the autosave slot.
     * @param match Match state to be saved
     */
    public void saveState(Match match) {
        SlotSave slotSave = new SlotSave();
        slotSave.save(SlotSave.SAVE_SLOT_AUTO, match);
    }

    /**
     * Load match state from autosave slot.
     * @return Match state at beginning of players turn.
     */
    public Match restoreState() {
        SlotSave slotSave = new SlotSave();
        return slotSave.load(SlotSave.SAVE_SLOT_AUTO);
    }
}
