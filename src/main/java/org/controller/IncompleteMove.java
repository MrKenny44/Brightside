package org.controller;

import org.model.board.Coordinate;
import org.model.cards.Card;

public class IncompleteMove
{
    private Card lockedCard = null;
    private int targetIndex = 0;
    private int requiredFields = 0;
    Coordinate[] targets = null;

    Card lockedCard()
    {
        return lockedCard;
    }

    boolean noCardIsLocked()
    {
        return lockedCard == null;
    }

    void lockInCard(Card card)
    {
        lockedCard = card;
    }

    void removeLockedCard()
    {
        lockedCard = null;
    }

    int targetIndex()
    {
        return targetIndex;
    }

    void decrementTargetIndex()
    {
        targetIndex--;
    }

    void incrementTargetIndex()
    {
        targetIndex++;
    }

    void resetTargetIndex()
    {
        targetIndex = 0;
    }

    int requiredFields()
    {
        return requiredFields;
    }

    void setNoPossibleTargets()
    {
        requiredFields = -1;
    }

    void setNoFieldsRequired()
    {
        requiredFields = 0;
    }

    void setRequiredFields(int required)
    {
        requiredFields = required;
    }
}
