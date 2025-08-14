package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.Waiting;

public class WaitingState implements BotState
{

    BotStrategy strategy = new Waiting();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }
}
