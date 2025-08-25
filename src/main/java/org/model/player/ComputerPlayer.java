package org.model.player;

import org.controller.IncompleteMove;
import org.model.match.Match;
import org.model.player.strategy.CardMoveRelation;

import java.util.List;

public interface ComputerPlayer extends Player
{

    List<IncompleteMove> getOptimalMoves(Match match);

    void setID(int id);

}
