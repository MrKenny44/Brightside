package org.controller;

import org.model.*;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.MoveFactory;
import org.model.cards.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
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


    public int chooseCard(Card chosenCard) {
        this.lockedCard = chosenCard;
        possibleTargets = chosenCard.possibleTargets(match.getBoard(), match.getCurrentPlayerPosition(), match.getCurrentPlayer());

        if (possibleTargets.isEmpty()) {
            return -1; //Fehler: "Kein possible Target"
        }

        switch (chosenCard.identifier()) {
            case "LayMines" -> {
                targets = new Coordinate[2];
                return 2; //Returns the amount of target coordinates needed for the given card
            }
            case "Ram", "Steer", "Hook" -> {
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



    public int setTarget(Coordinate target) {
        if (!possibleTargets.contains(target)) {
            return possibleTargets.size();
        }
        for (int i = 0; i < targets.length && targets.length > 1; i++) {
            // Remove target, if changed mind (e.g taking mine back)
            if (targets[i] != null && targets[i].equals(target)) {
                targets[i] = null;
                targets = removeEmptyElements();
                targetIndex--;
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
    }

    // TRANSLATES BOARD TO SIMPLE UI SUITABLE FORMAT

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
        return new Dimension(match.getBoard().length(), match.getBoard().width());
    }

    public HashMap<Integer, Coordinate> playerShipMap(){
        HashMap<Integer, Coordinate> map = new HashMap<>();
        for (Player p: match.getPlayers()) {
            map.put(p.getPlayerID() , match.getBoard().findShip(p.getPlayerID()).e1());
        }
        return map;
    }


    /**
    public String[][] getBoard() {
        String[][] board = new String[match.getBoard().width()][match.getBoard().length()];
        HashMap<Coordinate, Entity> boardLayout = match.getBoard().boardLayout();
        for(int lane = 1; lane <= match.getBoard().width(); lane++) {
            for(int progress = 1; progress <= match.getBoard().length(); progress++) {
                Coordinate field = new Coordinate(lane, progress);
                if (boardLayout.containsKey(field)) {
                    if(boardLayout.get(field).isShip()) {
                        board[lane][progress] = "ship" + ((Ship)boardLayout.get(field)).playerID();
                    }
                    if(boardLayout.get(field).isMine()) {
                        board[lane][progress] = "mine";
                    }
                    if(boardLayout.get(field).isRock()) {
                        board[lane][progress] = "rock";
                    }
                } else
                    board[lane][progress] = "";
            }
        }
        return board;
    }
    */

    /**
     * Board
     * - was drauf ist
     * - wie groß es ist
     *
     *
     *
     *
     *
     */

}
