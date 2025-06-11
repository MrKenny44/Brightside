package org.model.player.stateDecision;

import org.model.match.Match;
import org.model.player.state.BotState;

public interface StateDecider
{

    BotState decideOnState(Match match);

}
