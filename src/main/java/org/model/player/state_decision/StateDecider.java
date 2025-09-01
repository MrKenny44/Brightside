package org.model.player.state_decision;


import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

public interface StateDecider
{

    BotState decideOnState(Match match);

    List<BotState> states();

}
