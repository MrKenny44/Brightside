package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie definiert das spielerische Verhalten eines Computergegners. Dahingehend
 * durchlaufen mögliche Spielzüge einen Evaluierungsprozess, nachdem die Eignung des Spielzugs
 * innerhalb dieser Verhaltensstrategie bewertet wird.</p>
 *
 * <p>Diese Variante dient dazu, in bestimmten Spielsituationen beabsichtigt auf das Ausspielen von
 * Handkarten zu verzichten, mit dem Ziel, dass sich im weiteren Verlauf des Spiels
 * eine bessere Gelegenheit für diese ergibt.
 * Dahingehend eignet sich diese Strategie nicht für den starren Einsatz in
 * einem {@link org.model.player.ClosedBot}, sondern sollte an den richtigen Stellen in adaptiven
 * Bot-Klassen eingesetzt werden.
 * </p>
 */
public class Waiting implements BotStrategy
{

    @Override
    public Score evaluateMove(Move move, MatchSimulation preMove, MatchSimulation postMove)
    {
        // DO ABSOLUTELY NOTHING
        return Score.loss();
    }

    @Override
    public List<IncompleteMove> pruneMoves(List<IncompleteMove> candidates,
                                    MatchSimulation simulatedState)
    {
        // remove all candidates
        return List.of();
    }
}
