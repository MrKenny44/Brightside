package org.controller;

import org.model.*;
import org.model.board.Board;
import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.moves.MoveFactory;
import org.model.cards.*;
import org.saveload.Memento;
import org.saveload.Persistence;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Autoformatieren: strg, alt, l
 */

public class MatchController {

    private Match match;
    Card lockedCard = null;
    Coordinate[] targets = null;
    int targetIndex = 0;
    List<Coordinate> possibleTargets;
    int requiredFields;
    Memento memento;

    public MatchController(Match match) {
        this.match = match;
        this.memento = new Memento();
    }

    public Board executeMove() {
        Card locked = lockedCard;
        Coordinate[] t = targets;
        resetGUIParameters();
        MoveFactory moveFactory = new MoveFactory();
        match.getCurrentPlayer().getLoadout().playCard(locked);
        return match.executeMove(moveFactory.makeMove(locked, t));
    }

    public void chooseCard(Card chosenCard) {
        if(match.getMatchState().isRunning()) {
            this.lockedCard = chosenCard;
            possibleTargets = chosenCard.possibleTargets(match.getBoard(), match.getCurrentPlayerPosition(), match.getCurrentPlayer());

            if (possibleTargets.isEmpty()) {
                requiredFields = -1; //Fehler: "Kein possible Target"
            } else {
                switch (chosenCard.identifier()) {
                    case Card.layMines -> {
                        targets = new Coordinate[2];
                        requiredFields = targets.length; //Returns the amount of target coordinates needed for the given card
                    }
                    case Card.ram, Card.steer, Card.hook, Card.maneuver -> {
                        targets = new Coordinate[1];
                        requiredFields = targets.length;
                    }
                    default -> {
                        targets = new Coordinate[0];
                        executeMove();
                        requiredFields = 0;
                    }
                }
            }
        }
    }

    public int setTarget(Coordinate target) {
        if(lockedCard == null) {
            return -1;
        }
        if (!possibleTargets.contains(target)) {
            return possibleTargets.size();
        }
        for (int i = 0; i < targets.length && targets.length > 1; i++) {
            // Remove target, if changed mind (e.g taking mine back)
            if (targets[i] != null && targets[i].equals(target)) {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
                System.out.println("HI");
                return possibleTargets.size();
            }
        }
        this.targets[targetIndex] = target;
        if (targetIndex == targets.length - 1) {
            executeMove();
        } else
            targetIndex++;
        return possibleTargets.size();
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
        requiredFields = -1;
        possibleTargets = new ArrayList<>();
    }

    public boolean newRoundStarted() {
        return match.getNumberTurns() == 0;
    }

    public int rounds() {
        return match.getNumberRounds();
    }

    public void endTurn(){
        match.endTurn();
        resetGUIParameters();
    }

    public boolean resetTurn() {
        Match restored = match.getMemento().restoreState();
        if (restored == null) {
            return false;
        } else {
            this.match = restored;
            resetGUIParameters();
            return true;
        }
    }

    public boolean saveMatch(Persistence repo, String matchIdentification) {
        return repo.save(matchIdentification, match);
    }

    public Match loadMatch(Persistence repo, String matchIdentification) {
        match = repo.load(matchIdentification);
        return match;
    }

    public HashMap<Coordinate, Entity> getBoard() {
        return match.getBoard().boardLayout();
    }

    public Player getCurrentPlayer() {
        return match.getCurrentPlayer();
    }

    public List<Card> getCurrentHand(){ return match.getCurrentPlayer().getLoadout().getHand(); }

    /**
     * @return Breite, Höhe
     */
    public Dimension getBoardDimension(){
        return new Dimension(match.getBoard().maxProgress(), match.getBoard().maxLane());
    }

    public HashMap<Integer, Coordinate> playerShipMap(){
        HashMap<Integer, Coordinate> map = new HashMap<>();
        for (Player p: match.getActivePlayers()) {
            map.put(p.getPlayerID() , match.getBoard().findShip(p.getPlayerID()).e1());
        }
        return map;
    }

    public Match getMatch() {
        return match;
    }

    public List<Coordinate> getPossibleTargets() {
        return possibleTargets;
    }

    public int getRequiredFields() {
        return requiredFields;
    }

    public boolean isGameOver() {
        return match.getActivePlayers().size() == 1;
    }

    public List<Integer> getWinners() {
        return match.getBoard().winners();
    }
}

