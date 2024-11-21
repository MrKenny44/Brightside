package org.controller;

import org.model.Card;
import org.model.Coordinate;
import org.model.Direction;
import org.model.Match;
import org.model.moves.Move;
import org.model.moves.MoveFactory;

public class MatchController {

    private final Match match;

    public MatchController(Match match) {
        this.match = match;
    }

    // match.executeMove(makeMove(card));



    public Move makeMove(Card card,  Coordinate[] targets) {
        MoveFactory moveFactory = new MoveFactory();
        Coordinate position = match.getCurrentPLayerPosition();
        switch(card) {
            case HOOK -> {
                return moveFactory.createHookMove(targets[0]);
            }
            case FORWARD_ONE -> {
                return  moveFactory.createForwardMove(1);
            }
            case FORWARD_TWO -> {
                return moveFactory.createForwardMove(2);
            }
            case RAM -> {
                return moveFactory.createRamMove(position, targets[0]);
            }
            case MANEUVER -> {
                return moveFactory.createManeuverMove(Direction.FORWARD);
            }
            case STEER -> {
                return moveFactory.createSteerMove(position, targets[0]);
            }
            case BROADSIDE_LEFT -> {
                return moveFactory.createBroadsideMove(Direction.LEFT);
            }
            case BROADSIDE_RIGHT -> {
                return moveFactory.createBroadsideMove(Direction.RIGHT);
            }
            case LAY_MINES -> {
                return moveFactory.createLayMinesMove(targets);
            }
            default -> {
                throw new RuntimeException("Unknown Card " + card);
            }
        }

    }



}
