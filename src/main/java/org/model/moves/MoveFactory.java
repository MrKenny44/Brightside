package org.model.moves;

import org.model.Coordinate;
import org.model.Direction;

public class MoveFactory {

    public BroadsideMove createBroadsideMove(Direction direction) {
        return new BroadsideMove(direction);
    }

    public SteerMove createSteerMove(Coordinate position,  Coordinate target) {
        Direction direction = computeVector(position, target);
        return new SteerMove(direction);
    }

    public ForwardMove createForwardMove(int howMany) {
        return new ForwardMove(howMany);
    }

    public HookMove createHookMove(Coordinate target) {
        return new HookMove(target);
    }

    public LayMinesMove createLayMinesMove(Coordinate[] targets) {
        return new LayMinesMove(targets);
    }

    public RamMove createRamMove(Coordinate position,  Coordinate target) {
        Direction direction = computeVector(position, target);
        return new RamMove(direction);
    }

    public ManeuverMove createManeuverMove(Direction direction) {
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
