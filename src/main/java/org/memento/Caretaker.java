package org.memento;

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
