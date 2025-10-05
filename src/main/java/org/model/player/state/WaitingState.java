package org.model.player.state;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.Waiting;
/**
 * <p>Diese Klasse ist Teil des <strong>State Patterns</strong>: Enthält die Strategie
 * {@link Waiting}</p>.
 */
public class WaitingState implements BotState
{

    BotStrategy strategy = new Waiting();

    @Override
    public BotStrategy strategy()
    {
        return strategy;
    }
}
