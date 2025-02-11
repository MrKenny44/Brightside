package org.memento;

/**
 * MatchMemento speichert einen früheren Match Zustand im JSON Format.
 *
 * <p>Diese Klasse ist Teil des <strong>Memento Entwurfsmusters</strong>: Memento Komponente, die vom Urheber erstellt wird
 * und einen internen Zustands des Urhebers speichert.</p>
 */
public class MatchMemento implements IMemento{

    private String stateJSON;

    public void setState(String stateJSON) {
        this.stateJSON = stateJSON;
    }

    public String getState() {
        return stateJSON;
    }


}
