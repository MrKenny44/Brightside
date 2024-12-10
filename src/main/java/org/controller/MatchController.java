package org.controller;

import org.model.*;
import org.model.moves.MoveFactory;

import java.util.ArrayList;
import java.util.List;

public class MatchController {

    private final Match match;
    Card lockedCard = null;
    Coordinate[] targets = null;
    int targetIndex = 0;
    List<Coordinate> possibleTargets;

    public MatchController(Match match) {
        this.match = match;
    }

    public Board executeMove() {
        Card locked = lockedCard;
        Coordinate[] t = targets;
        resetGUIParameters();
        MoveFactory moveFactory = new MoveFactory();
        match.getCurrentPlayer().getLoadout().playCard(locked);
        return match.executeMove(moveFactory.makeMove(locked, t));
    }

    public List<Card> getCurrentPlayerHand() {
        return match.getCurrentPlayer().getLoadout().getHand();
    }

    public int chooseCard(Card chosenCard) {
        this.lockedCard = chosenCard;
        possibleTargets = getPossibleTargets(chosenCard, match.getCurrentPlayerPosition());
        if(possibleTargets.isEmpty()) {
            return -1; //Fehler: "Kein possible Target"
        }
        switch(chosenCard) {
            case LAY_MINES -> {
                targets = new Coordinate[2];
                return 2; //Returns the amount of target coordinates needed for the given card
            }
            case RAM, STEER, HOOK -> {
                targets = new Coordinate[1];
                return 1;
            }
            default -> {
                targets = new Coordinate[0];
                executeMove();
                return 0;
            }

        }
    }

    public boolean setTarget(Coordinate target) {
        if(!possibleTargets.contains(target)) {
            return false;
        }
        for (int i = 0; i < targets.length && targets.length > 1; i++) {
            // Remove target, if changed mind (e.g taking mine back)
            if (targets[i] != null && targets[i].equals(target)) {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
                return true;
            }
        }
        this.targets[targetIndex] = target;
        if(targetIndex == targets.length-1) {
            executeMove();
        } else
            targetIndex++;
        return true;
    }

    private Coordinate[] removeEmptyElements() {
        Coordinate[] targetsCpy = new Coordinate[targets.length];
        int indexCpy = 0;
        for (Coordinate target : targets) {
            if (target != null) {
                targetsCpy[indexCpy++] = target;
            }
        }
        return targetsCpy;
    }

    private List<Coordinate> getPossibleTargets(Card chosenCard, Coordinate position) {
        List<Coordinate> possibleTargets = new ArrayList<>();
        switch(chosenCard){
            case FORWARD_ONE -> {
                Direction[] dirs = new Direction[]{Direction.FORWARD};
                if(match.getBoard().canMoveShip(match.getCurrentPlayer().getPlayerID(), dirs).isValid())
                    possibleTargets.add(new Coordinate(position.lane(), position.progress() + 1));
                return possibleTargets;

            }
            case FORWARD_TWO -> {
                Direction[] dirs = new Direction[]{Direction.FORWARD, Direction.FORWARD};
                if(match.getBoard().canMoveShip(match.getCurrentPlayer().getPlayerID(), dirs).isValid())
                    possibleTargets.add(new Coordinate(position.lane(), position.progress() + 2));
                return possibleTargets;
            }
            case STEER -> {
                Coordinate right = new Coordinate(position.lane() + 1, position.progress() + 1);
                Coordinate left = new Coordinate(position.lane() - 1, position.progress() + 1);
                if(match.getBoard().canSteerShip(match.getCurrentPlayer().getPlayerID(), right).isValid()) {
                    possibleTargets.add(right);
                }
                if(match.getBoard().canSteerShip(match.getCurrentPlayer().getPlayerID(), left).isValid()) {
                    possibleTargets.add(left);
                }
                return possibleTargets;
            }
            case RAM -> {
                possibleTargets.add(new Coordinate(position.lane(), position.progress() + 1));//Up
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() + 1));//RightUp
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() + 1));//LeftUp
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress()));//Left
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress()));//Right
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() - 1));//RightDown
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() - 1));//LeftDown
                possibleTargets.add(new Coordinate(position.lane(), position.progress() + 1));//Down
                for (Coordinate c: possibleTargets) {
                    if (!(match.getBoard().canSteerShip(match.getCurrentPlayer().getPlayerID(), c).isValid())){
                        possibleTargets.remove(c);
                    }
                }
                return possibleTargets;
            }
            case MANEUVER -> {
                Coordinate possible = new Coordinate(position.lane(), position.progress() + 2);
                if(match.getBoard().canManeuverShip(match.getCurrentPlayer().getPlayerID(),possible).isValid())
                    possibleTargets.add(possible);
                return possibleTargets;
            }
            case BROADSIDE_LEFT -> {
                Direction dir = Direction.LEFT;
                if(match.getBoard().canShoot(match.getCurrentPlayer().getPlayerID(), dir).isValid())
                    possibleTargets.add(new Coordinate(position.lane() - 1, position.progress()));
                return possibleTargets;
            }
            case BROADSIDE_RIGHT -> {
                Direction dir = Direction.RIGHT;
                if(match.getBoard().canShoot(match.getCurrentPlayer().getPlayerID(), dir).isValid())
                    possibleTargets.add(new Coordinate(position.lane() + 1, position.progress()));
                return possibleTargets;
            }
            case HOOK -> {
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() + 2));//Left1
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() + 3));//Left2
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() + 2));//Right1
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() + 3));//Right2
                for (Coordinate c: possibleTargets) {
                    if (!(match.getBoard().canHook(match.getCurrentPlayer().getPlayerID(), c).isValid())){
                        possibleTargets.remove(c);
                    }
                }
                return possibleTargets;
            }
            case LAY_MINES -> {
                for(int i = 1; i <= match.getBoard().width(); i++){
                    Coordinate possible = new Coordinate(i, position.progress() + 4);
                    if(match.getBoard().canLayMine(match.getCurrentPlayer().getPlayerID(), possible).isValid())
                        possibleTargets.add(possible);
                }
                return possibleTargets;
            }
            default -> {
                throw new IllegalStateException("Unexpected value: " + chosenCard);
            }
        }
    }


    public Card getLockedCard() {
        return lockedCard;
    }

    public Coordinate[] getTargets() {
        return targets;
    }

    public int getTargetIndex() {
        return targetIndex;
    }

    private void resetGUIParameters() {
        lockedCard = null;
        targets = null;
        targetIndex = 0;
        possibleTargets = new ArrayList<>();
    }

    public boolean newRoundStarted() {
        return match.getNumberTurns() == 0;
    }

    public Board endTurn(){
        return match.endTurn();
    }

    // TODO: TRANSLATE BOARD TO SIMPLE UI SUITABLE FORMAT
    public Board getBoard() {
        return match.getBoard();
    }


}
