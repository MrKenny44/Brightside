package org.model.player.state;

import org.model.player.AdaptiveBot;
import org.model.player.strategy.BotStrategy;

public interface BotState
{
    BotStrategy strategy();
}
