package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.observer.ObserverSubject;
import org.saveload.Persistence;
import java.util.HashMap;
import java.util.List;

public interface MatchProxy extends ObserverSubject, AutoCloseable {
    void setTargetAndExecuteMove(Coordinate c);

    void endTurn();

    void resetTurn();

    void setHoverTargets(Card card);

    void pauseMatch();

    void checkAndHandleNextPlayer();

    void chooseCardAndExecute(Card c);

    boolean computerPlayerIsProcessing();

    boolean currentPlayerIsHuman();

    boolean isGameOver();

    boolean saveMatch(Persistence repo, String matchIdentification);

    int requiredFields();

    int targetIndex();

    int findPlayerIndex(int playerID);

    int findPlayerIndex(Player playerByID);

    String getTranscript();

    Player currentPlayer();

    Player findPlayerByID(int i);

    List<Coordinate> possibleTargets();

    List<Card> currentHand();

    List<Integer> winners();

    List<Coordinate> hoverTargets();

    HashMap<Coordinate, Entity> board();

    Match getMatch();

    void executeMoveIfReady();
}
