package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als Nächstes annehmen soll.
 * Dieser StateDecider hält anders als die anderen Implementierungen dieses Interfaces keine
 * {@link BotState}, sondern eine Liste an weiteren {@link StateDecider}n. Damit wird ermöglicht,
 * das Verhalten eines Computergegners in verschiedene Phasen zu unterteilen. Eine Phase ist dabei
 * definiert durch einen anteiligen Bereich des Spielfeldes. Somit agiert der Computergegner je nach
 * Position auf dem Spielfeld nach einem dieser Phase zugeordneten {@link StateDecider}.
 * Die Phasen sind, soweit möglich, immer gleich großen Anteilen auf dem Spielfeld zugeordnet und
 * werden nach Reihenfolge in der angegebenen Liste von Beginn bis Ende des Spielfeldes zugewiesen.
 * </p>
 */
public class PhaseDriven implements StateDecider
{
    List<StateDecider> stateDeciders;
    StateDecider currentStateDecider;

    public PhaseDriven(List<StateDecider> stateDeciders)
    {
        this.stateDeciders = stateDeciders;
        currentStateDecider = stateDeciders.getFirst();
    }

    @Override
    public BotState decideOnState(Match match)
    {
        int playerProgress = match.currentPlayerPosition().progress();
        int phaseRange = phaseRange(match);
        int idx = playerProgress % phaseRange == 0
            ? playerProgress / phaseRange - 1
            : playerProgress / phaseRange;

        if (idx >= stateDeciders.size())
        {
            idx = stateDeciders.size() - 1;
        }
        currentStateDecider = stateDeciders.get(idx);
        return currentStateDecider.decideOnState(match);
    }

    @Override
    public List<BotState> states()
    {
        return List.of();
    }

    public List<StateDecider> stateDeciders()
    {
        return stateDeciders;
    }

    int phaseRange(Match match)
    {
        return match.maxProgress() / stateDeciders.size();
    }
}
