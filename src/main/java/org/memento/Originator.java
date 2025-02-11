package org.memento;

/**
 * <p>Teil des <strong>Memento Entwurfsmusters</strong>: Originator stellt Methoden bereit, die der Urheber nutzt,
 * um seinen Zustand in ein Memento Objekt zu überführungen oder einen früheren Zustand aus einem Memento Objekt zu überschreiben.</p>
 */
public interface Originator {

    IMemento stateInMemento();
    void stateFromMemento(IMemento memento);

}
