package org.observer;

public interface MatchObserver {

    void update(UIState UIState);

    default void delayProcess()
    {
        try
        {
            Thread.sleep(100);
        } catch (InterruptedException e)
        {
            e.printStackTrace();
        }
    }

}
