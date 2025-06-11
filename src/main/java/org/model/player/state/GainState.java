package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;

public class GainState implements BotState
{
    BotStrategy strategy = new MaximizeGain();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }

}
