package org.model.moves;

import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.*;
public class MoveFactory {

    public Move makeMove(Card card, Coordinate[] targets)
    {
        if (card == null)
        {
            throw new NullPointerException("card is null");
        }

        switch(card) {
            case Hook h ->
            {
                return createHookMove(targets[0]);
            }
            case ForwardOne fo ->
            {
                return  createForwardMove(1);
            }
            case ForwardTwo ft ->
            {
                return createForwardMove(2);
            }
            case Ram r ->
            {
                return createRamMove(targets[0]);
            }
            case Maneuver m ->
            {
                return createManeuverMove(targets[0]);
            }
            case Steer s ->
            {
                return createSteerMove(targets[0]);
            }
            case BroadsideRight br ->
            {
                return createBroadsideMove(Direction.RIGHT);
            }
            case BroadsideLeft bl ->
            {
                return createBroadsideMove(Direction.LEFT);
            }
            case LayMines l ->
            {
                return createLayMinesMove(targets);
            }
            default -> throw new RuntimeException("Unknown Card.");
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
