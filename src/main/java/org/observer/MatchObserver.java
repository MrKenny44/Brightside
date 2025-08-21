package org.observer;

public interface MatchObserver
{
    void update(UIState UIState);

    default void delayProcess()
    {
        try
        {
            Thread.sleep(10);
        }
        catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }
    }
}
