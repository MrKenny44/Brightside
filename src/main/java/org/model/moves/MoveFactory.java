package org.model.moves;

import org.model.Card;
import org.model.Coordinate;
import org.model.Direction;

public class MoveFactory {

    public Move makeMove(Card card, Coordinate[] targets, Coordinate position) {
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
                return createRamMove(position, targets[0]);
            }
            case MANEUVER -> {
                return createManeuverMove(Direction.FORWARD);
            }
            case STEER -> {
                return createSteerMove(position, targets[0]);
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

    private SteerMove createSteerMove(Coordinate position,  Coordinate target) {
        Direction direction = computeVector(position, target);
        return new SteerMove(direction);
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

    private RamMove createRamMove(Coordinate position,  Coordinate target) {
        Direction direction = computeVector(position, target);
        return new RamMove(direction);
    }

    private ManeuverMove createManeuverMove(Direction direction) {
        return new ManeuverMove(direction);
    }

    private Direction computeVector(Coordinate position, Coordinate target) {
        int progressDelta = target.progress() - position.progress();
        int laneDelta = target.lane() - position.lane();
        String deltas = laneDelta + "/" + progressDelta;
        switch (deltas) {
            case "0/1" -> {
                return Direction.FORWARD;
            }
            case "1/1" -> {
                return Direction.FORWARD_RIGHT;
            }
            case "1/0" -> {
                return Direction.RIGHT;
            }
            case "1/-1" -> {
                return Direction.BACKWARD_RIGHT;
            }
            case "0/-1" -> {
                return Direction.BACKWARD;
            }
            case "-1/-1" -> {
                return Direction.BACKWARD_LEFT;
            }
            case "-1/0" -> {
                return Direction.LEFT;
            }
            case "-1/1" -> {
                return Direction.FORWARD_LEFT;
            }
            default -> throw new IllegalStateException("Unexpected value: " + deltas);
        }

    }


}
