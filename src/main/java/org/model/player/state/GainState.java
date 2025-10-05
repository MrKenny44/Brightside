package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;

/**
 * <p>Diese Klasse ist Teil des <strong>State Patterns</strong>: Enthält die Strategie
 * {@link MaximizeGain}</p>.
 */
public class GainState implements BotState
{
    BotStrategy strategy = new MaximizeGain();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }

}
