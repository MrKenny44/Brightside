package org.model.player;

import org.model.match.Match;
import org.model.moves.Move;
import org.model.player.strategy.CardMoveRelation;

import java.util.List;

public interface ComputerPlayer extends Player
{

    List<CardMoveRelation> getOptimalMoves(Match match);

    void setID(int id);

}
