package org.controller;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class Executor
{

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public ScheduledFuture<?> future;

    public void schedule(Runnable task, long delay, TimeUnit unit)
    {
        Runnable wrapped = () ->
        {
            try
            {
                task.run();
            }
            catch (Throwable t)
            {
                System.err.println("Uncaught exception in scheduled task: " + t);
                t.printStackTrace();
                throw t;
            }
        };
        future = executor.schedule(wrapped, delay, unit);
    }

    public void shutdown()
    {
        if (future != null && !future.isDone())
        {
            future.cancel(false);
        }
        executor.shutdown();
    }

    public ScheduledFuture<?> future()
    {
        return future;
    }


}
