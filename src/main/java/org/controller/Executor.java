package org.controller;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class Executor
{

    private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public void schedule(Runnable task, long delay, TimeUnit unit)
    {
        executor.schedule(task, delay, unit);
    }

    public void shutdown()
    {
        executor.shutdown();
    }


}
