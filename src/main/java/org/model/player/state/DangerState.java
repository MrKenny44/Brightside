package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizePain;

public class DangerState implements BotState
{
    BotStrategy strategy = new MaximizePain();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }

}
