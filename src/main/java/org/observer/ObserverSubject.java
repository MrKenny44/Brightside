package org.observer;

public interface ObserverSubject {

    void registerObserver(MatchObserver observer);
    void removeObserver(MatchObserver observer);
    void notifyObservers(NextStep nextStep);

}
