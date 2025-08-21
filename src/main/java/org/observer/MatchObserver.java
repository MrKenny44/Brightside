package org.observer;


/**
 * <p>Teil des <strong>Oberver Patterns</strong>.</p>
 *
 * <p>Als MatchObserver werden vom Match beteiligte GUI-Komponenten bei Änderungen des
 * Match-Zustandes benachrichtigt und können entsprechende Elemente der grafischen Oberfläche
 * anpassen.</p>
 */
public interface MatchObserver
{
    /**
     * Steuert Elemente des Observers an, welche sich nach einer Benachrichtigung aktualisieren
     * sollen.
     * @param UIState Aktualisierter Zustand einer GUI-Komponente.
     */
    void update(UIState UIState);


    /**
     * Verzögert den weiteren Programmverlauf um 1000ms.
     */
    default void delayProcess()
    {
        try
        {
            Thread.sleep(1000);
        }
        catch(InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }
}
