package org.observer;

public interface MatchObserver
{
    void update(UIState UIState);

    default void delayProcess()
    {
        try
        {
            Thread.sleep(1000);
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }
}
