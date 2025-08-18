package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.observer.ObserverSubject;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public interface MatchProxy extends ObserverSubject, AutoCloseable
{
    void chooseTargetAndExecuteMoveIfReady(Coordinate c);

    void endTurn();

    void resetTurn();

    void pauseMatch();

    void checkAndHandleNextPlayer();

    void chooseCardAndExecuteIfReady(Card chosenCard);

    int stillRequiredTargets();

    void resetMoveInProgress();

    boolean computerPlayerIsProcessing();

    boolean currentPlayerIsHuman();

    boolean isGameOver();

    boolean moveInProgressIsImpossible();

    Optional<Card> chosenCard();

    int findPlayerIndex(int playerID);

    int findPlayerIndex(Player playerByID);

    String getTranscript();

    Player currentPlayer();

    Player findPlayerByID(int i);

	List<Coordinate> possibleTargetsForCard(Card card);

	List<Coordinate> possibleTargets();

    List<Card> currentHand();

    List<Integer> winners();

    HashMap<Coordinate, Entity> board();

    Match getMatch();
}
