package org.controller;

import org.model.board.Coordinate;
import org.model.cards.*;
import org.model.match.Match;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class IncompleteMove
{
    private Optional<Card> chosenCard = Optional.empty();
    private int totalRequiredTargets = 0;
    private final List<Coordinate> targets = new ArrayList<>(2);

    public Optional<Card> chosenCard()
    {
        return chosenCard;
    }

    int totalRequiredTargets()
    {
        return totalRequiredTargets;
    }

    public boolean isNowComplete()
    {
        if(chosenCard.isEmpty())
        {
            return false;
        }
        else
        {
            return stillRequiredTargets() == 0;
        }
    }

    public int stillRequiredTargets()
    {
        return totalRequiredTargets - targets.size();
    }

    public Coordinate[] targets()
    {
		return targets.toArray(Coordinate[]::new);
    }

    public void setOrUnsetTarget(Coordinate target)
    {
        if(targets.contains(target))
        {
            targets.remove(target);
        }
        else if(stillRequiredTargets() > 0)
        {
            targets.add(target);
        }
    }

	public void chooseCard(Card chosenCard)
    {
        targets.clear();
        this.chosenCard = Optional.of(chosenCard);

        totalRequiredTargets = switch (chosenCard)
        {
            case LayMines _ -> 2;
            case Ram _, Steer _, Hook _, Maneuver _ -> 1;
            default -> 0;
        };
    }
}