package org.memento;

/**
 *  * <p>Diese Klasse ist Teil des <strong>Memento Entwurfsmusters</strong>: Agiert als Aufbewahrer des {@link IMemento} Interfaces. Der Aufbewahrer
 *  * hat die Aufgabe das aktuelle Memento Objekt zu halten. Dabei ist wichtig dass hier lediglich das Interface gehalten wird. Somit ist ausgeschlossen, dass
 *  * diese Klasse den internen Speicherstand des Mementos manipulieren kann. Zudem bedient sich der Aufbewahrer an die Methoden des {@link MementoOriginator},
 *  * die hier durch das {@link org.model.match.Match} implementiert sind, um das Sichern und Wiederherstellen des internen Match Zustandes zu steuern.</p>
 */
public class Caretaker {

    private IMemento memento;

    public Caretaker(MementoOriginator originator)
    {
        saveState(originator);
    }

    public void restoreState(MementoOriginator originator)
    {
        originator.stateFromMemento(memento);
    }

    public void saveState(MementoOriginator originator)
    {
        memento = originator.stateInMemento();
    }

}
