package org.model.player.stateDecision;

import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;
import java.util.Map;

public interface StateDecider
{

    BotState decideOnState(Match match);

    List<BotState> states();

}
