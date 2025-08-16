package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.observer.ObserverSubject;
import java.util.HashMap;
import java.util.List;

public interface MatchProxy extends ObserverSubject, AutoCloseable
{
    void setTargetAndExecuteMove(Coordinate c);

    void endTurn();

    void resetTurn();

    void pauseMatch();

    void checkAndHandleNextPlayer();

    void chooseCardAndExecute(Card c);

    void executeMoveIfReady();

    int stillRequiredFields();

    void resetMoveInProgress();

    boolean computerPlayerIsProcessing();

    boolean currentPlayerIsHuman();

    boolean isGameOver();

    boolean moveInProgressIsImpossible();

    Card lockedCard();

    int findPlayerIndex(int playerID);

    int findPlayerIndex(Player playerByID);

    String getTranscript();

    Player currentPlayer();

    Player findPlayerByID(int i);

    List<Coordinate> possibleTargets();

    List<Card> currentHand();

    List<Integer> winners();

    HashMap<Coordinate, Entity> board();

    Match getMatch();
}
