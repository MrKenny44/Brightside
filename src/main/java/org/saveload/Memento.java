package org.saveload;

import org.model.matchConfig.Match;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;

/**
 * <p>Die Memento Klasse wird verwendet, um einen vorherigen Match Zustand zu speichern und diesen wieder herzustellen.</p>
 *
 * <p>Dafür nutzt die Klasse das <strong>Memento Entwurfsmuster</strong>.</p>
 *
 * <p>In diesem Fall wird der {@link Match} Zustand einmalig am Anfang eines jeden Spielzugs gespeichert. Die Wiederherstellung dieses
 * Zustandes kann innerhalb des dazugehörigen Spielzugs beliebig zu jedem Zeitpunkt erfolgen und ermöglicht es dem Spieler seinen
 * Zug von vorne zu beginnen.</p>
 */
public class Memento {

    private final String saveSlot;

    public Memento(String saveSlot) {
        this.saveSlot = saveSlot;
    }

    /**
     * Speichert den Match Zustand in den Autosave slot.
     * @param match Match Zustand, der gesichert werden soll.
     */
    public void saveState(Match match)
    {
        SlotSave slotSave = new SlotSave();
        String matchJson = slotSave.serialize(match);
        try
        {
            File directory = new File(SlotSave.SAVE_FOLDER);
            if (!directory.exists() && !directory.mkdirs())
            {
                throw new FileNotFoundException("Could not create folder: " + SlotSave.SAVE_FOLDER);
            }
            File file = new File(SlotSave.SAVE_FOLDER, saveSlot);
            try (FileWriter writer = new FileWriter(file))
            {
                writer.write(matchJson);
            }
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Lädt ein gespeichertes Match aus dem Autosave slot.
     * @return Match Zustand zu Beginn des Spielzugs.
     */
    public Match restoreState()
    {
        SlotSave slotSave = new SlotSave();
        return slotSave.load(saveSlot);
    }
}
