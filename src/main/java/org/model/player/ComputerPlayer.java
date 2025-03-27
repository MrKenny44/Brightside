package org.model.player;

import org.model.match.Match;
import org.model.moves.Move;

import java.util.List;

public interface ComputerPlayer extends Player {

    List<Move> getOptimalMoves(Match match);



}
