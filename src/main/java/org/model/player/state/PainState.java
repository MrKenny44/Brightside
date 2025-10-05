package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.MaximizePain;

/**
 * <p>Diese Klasse ist Teil des <strong>State Patterns</strong>: Enthält die Strategie
 * {@link MaximizePain}</p>.
 */
public class PainState implements BotState
{
    BotStrategy strategy = new MaximizePain();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }

}
