package org.controller;

import org.model.*;
import org.model.moves.MoveFactory;
import org.util.T2;

import java.util.ArrayList;
import java.util.List;

public class MatchController {

    private final Match match;
    Card lockedCard = null;
    Coordinate[] targets = null;
    int targetIndex = 0;
    List<Coordinate> validatedTargets;

    public MatchController(Match match) {
        this.match = match;
    }

    public Board executeMove() {
        Card locked = lockedCard;
        Coordinate[] t = targets;
        lockedCard = null;
        targets = null;
        targetIndex = 0;
        MoveFactory moveFactory = new MoveFactory();
        return match.executeMove(moveFactory.makeMove(locked, t));
    }

    public List<Card> getCurrentPlayerHand() {
        return match.getCurrentPlayer().getLoadout().getHand();
    }

    public int chooseCard(Card chosenCard) {
        this.lockedCard = chosenCard;
        List<Coordinate> possibleTargets = getPossibleTargets(chosenCard, match.getCurrentPlayerPosition());
        validatedTargets = validateTargets(chosenCard, possibleTargets);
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

    public void setTarget(Coordinate target) {
        for (int i = 0; i < targets.length && targets.length > 1; i++) {
            // Remove target, if changed mind
            if (targets[i] != null && targets[i].equals(target)) {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
                return;
            }
        }
        this.targets[targetIndex] = target;
        if(targetIndex == targets.length-1) {
            executeMove();
        } else
            targetIndex++;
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
                possibleTargets.add(new Coordinate(position.lane(), position.progress() + 1));
                return possibleTargets;
            }
            case FORWARD_TWO -> {
                possibleTargets.add(new Coordinate(position.lane(), position.progress() + 2));
                return possibleTargets;
            }
            case STEER -> {
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() + 1)); //Right
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() + 1)); //Left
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
                return possibleTargets;
            }
            case MANEUVER -> {
                possibleTargets.add(new Coordinate(position.lane(), position.progress() + 2));
                return possibleTargets;
            }
            case BROADSIDE_LEFT, BROADSIDE_RIGHT -> {
                return possibleTargets;
            }
            case HOOK -> {
                possibleTargets.add(new Coordinate(position.lane() -1, position.progress() + 2));//Left1
                possibleTargets.add(new Coordinate(position.lane() - 1, position.progress() + 3));//Left2
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() + 2));//Right1
                possibleTargets.add(new Coordinate(position.lane() + 1, position.progress() +3));//Right2
                return possibleTargets;
            }
            case LAY_MINES -> {
                for(int i = 1; i <= match.getBoard().width(); i++){
                    possibleTargets.add(new Coordinate(i, position.progress() + 4));
                }
                return possibleTargets;
            }
            default -> {
                throw new IllegalStateException("Unexpected value: " + chosenCard);
            }
        }

    }

    public List<Coordinate> validateTargets(Card chosenCard, List<Coordinate> targets){
        switch(chosenCard){
            case FORWARD_ONE -> {

            }
        }
        return null;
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

}
