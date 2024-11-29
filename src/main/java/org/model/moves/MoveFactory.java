package org.model.moves;

import org.model.Card;
import org.model.Coordinate;
import org.model.Direction;

public class MoveFactory {

    public Move makeMove(Card card, Coordinate[] targets) {
        if (card == null) {
            throw new NullPointerException("card is null");
        }

        switch(card) {
            case HOOK -> {
                return createHookMove(targets[0]);
            }
            case FORWARD_ONE -> {
                return  createForwardMove(1);
            }
            case FORWARD_TWO -> {
                return createForwardMove(2);
            }
            case RAM -> {
                return createRamMove(targets[0]);
            }
            case MANEUVER -> {
                return createManeuverMove(targets[0]);
            }
            case STEER -> {
                return createSteerMove(targets[0]);
            }
            case BROADSIDE_LEFT -> {
                return createBroadsideMove(Direction.LEFT);
            }
            case BROADSIDE_RIGHT -> {
                return createBroadsideMove(Direction.RIGHT);
            }
            case LAY_MINES -> {
                return createLayMinesMove(targets);
            }
            default -> {
                throw new RuntimeException("Unknown Card.");
            }
        }
    }


    private BroadsideMove createBroadsideMove(Direction direction) {
        return new BroadsideMove(direction);
    }

    private SteerMove createSteerMove(Coordinate target) {
        return new SteerMove(target);
    }

    private ForwardMove createForwardMove(int howMany) {
        return new ForwardMove(howMany);
    }

    private HookMove createHookMove(Coordinate target) {
        return new HookMove(target);
    }

    private LayMinesMove createLayMinesMove(Coordinate[] targets) {
        return new LayMinesMove(targets);
    }

    private RamMove createRamMove(Coordinate target) {
        return new RamMove(target);
    }

    private ManeuverMove createManeuverMove(Coordinate target) {
        return new ManeuverMove(target);
    }



}
