package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.observer.ObserverSubject;
import org.saveload.Persistence;
import org.saveload.SlotSave;

import java.util.HashMap;
import java.util.List;

public interface MatchProxy extends ObserverSubject
{
    Match getMatch();

    void checkAndHandleNextPlayer();

    boolean computerPlayerIsProcessing();

    String getTranscript();

    boolean currentPlayerIsHuman();

    Player currentPlayer();

    boolean isGameOver();

    List<Coordinate> possibleTargets();

    void setTarget(Coordinate c);

    void endTurn();

    void resetTurn();

    List<Card> currentHand();

    void chooseCard(Card c);

    int requiredFields();

    HashMap<Coordinate, Entity> board();

    int targetIndex();

    List<Integer> winners();

    boolean saveMatch(Persistence repo, String matchIdentification);

    List<Coordinate> hoverTargets();

    void setHoverTargets(Card card);

    void pauseMatch();

    int findPlayerIndex(int playerID);

    int findPlayerIndex(Player playerByID);

    Player findPlayerByID(int i);
}
