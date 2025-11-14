package org.model.player.state_decision;

import org.model.board.Coordinate;
import org.model.cards.BroadsideLeft;
import org.model.cards.BroadsideRight;
import org.model.cards.*;
import org.model.cards.Ram;
import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als Nächstes annehmen soll.
 * Diese Strategie entscheidet zwischen zwei Zuständen. Sollte eine Mindestanzahl von
 * "Interaktionskarten" im aktuellen Zug aus-spielbar sein, wird Zustand 2 ausgewählt.
 * Ansonsten wird der erste Zustand aus der states Liste als default ausgewählt.</p>
 */
public class CardSensitive implements StateDecider
{
    private final List<BotState> states;
    private static final int MINIMUM_AMOUNT = 3;
    private final List<String> interactionCards ;

    public CardSensitive(List<BotState> states)
    {
        this.states = states;
        interactionCards = new ArrayList<>();
        interactionCards.add(BroadsideRight.class.getSimpleName());
        interactionCards.add(BroadsideLeft.class.getSimpleName());
        interactionCards.add(Hook.class.getSimpleName());
        interactionCards.add(Ram.class.getSimpleName());
        interactionCards.add(Maneuver.class.getSimpleName());
    }

    @Override
    public BotState decideOnState(Match match)
    {
        if (minimumAmountOfInteractionsGiven(match))
        {
            return states.get(1);
        }
        return states.getFirst();
    }

    private boolean minimumAmountOfInteractionsGiven(Match match)
    {
        List<Card> hand = match.activePlayerByID(match.currentTurn()).loadout().hand();
        int actualAmount = 0;
        Coordinate playerPosition = match.currentPlayerPosition();
        int player = match.currentTurn();
        for (Card c : hand)
        {
            if (interactionCards.contains(c.getClass().getSimpleName()))
            {
                actualAmount += c.possibleTargets(match.board(), playerPosition, player).size();
            }
        }
        return actualAmount >= MINIMUM_AMOUNT;
    }

    public List<BotState> states()
    {
        return states;
    }
}
