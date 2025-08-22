package org.observer;

/**
 * <p>Teil des <strong>Observer Patterns</strong>.</p>
 *
 * <p>Ein ObserverSubject ist ein Objekt, bei dem die Änderung des internen Zustands dieses Objektes
 * über ein Observer Interface allen Beobachtern mitgeteilt wird, wodurch diese automatisch
 * aktualisiert werden.</p>
 */
public interface ObserverSubject
{
    /**
     * Registriert ein neuen Observer in der Liste der vorhandenen Observer.
     * @param observer {@link MatchObserver} Objekt, welches sich registriert.
     */
    void registerObserver(MatchObserver observer);

    /**
     * Entfernt einen Observer aus der Liste der vorhandenen Observer.
     * @param observer {@link MatchObserver} Objekt, welches entfernt wird.
     */
    void removeObserver(MatchObserver observer);

    /**
     * Benachrichtigung aller Observer über eine Änderung des Zustands.
     * @param UIState Aktualisierter Zustand einer GUI-Komponente.
     */
    void notifyObservers(UIState UIState);
}
