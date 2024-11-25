package org.controller;

import org.model.*;
import org.model.moves.MoveFactory;
import org.util.T2;

import java.util.List;


public class MatchController {

    private final Match match;
    Card lockedCard = null;
    Coordinate[] targets = null;
    int targetIndex = 0;

    public MatchController(Match match) {
        this.match = match;
    }

    public T2<Board, Boolean> executeMove() {
        Card locked = lockedCard;
        Coordinate[] t = targets;
        lockedCard = null;
        targets = null;
        targetIndex = 0;
        MoveFactory moveFactory = new MoveFactory();
        return match.executeMove(moveFactory.makeMove(locked, t, match.getCurrentPlayerPosition()));
    }

    public List<Card> getCurrentPlayerHand() {
        return match.getCurrentPlayer().getLoadout().getHand();
    }

    public int chooseCard(Card chosenCard) {
        this.lockedCard = chosenCard;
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
        for(int i = 0; i < targets.length; i++) {
            if(targets[i] != null) {
                targetsCpy[indexCpy++] = targets[i];
            }
        }
        return targetsCpy;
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
