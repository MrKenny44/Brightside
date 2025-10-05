package org.model.player.state_decision;

import org.model.match.Match;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state.GainState;
import org.model.player.state.WaitingState;

import java.util.List;

/**
 * <p>Diese Klasse ist Teil des <strong>Strategy Patterns:</strong>
 * Diese Strategie dient der Entscheidung darüber, welcher {@link BotState} ein
 * {@link org.model.player.AdaptiveBot} als nächstes annehmen soll.
 * Diese Variante betrachtet die Anzahl der Handkarten des aktuellen Spielers. Sollte eine
 * Mindestanzahl an Karten erreicht worden sein, so wird der {@link GainState} ausgewählt. Ist das
 * nicht der Fall, so wird ein Wartezustand ({@link WaitingState}) zurückgegeben. Eine Ausnahme
 * bildet die Sonderregelung, dass im letzten Drittel des Spielfeldes keine kartenbasierte
 * Entscheidung getroffen wird. In diesem Fall wird standardmäßig ({@link GainState}) ausgewählt.
 * </p>
 */
public class WaitForOpportunity implements StateDecider
{

    private final List<BotState> states;

	public WaitForOpportunity(List<BotState> states)
    {
        this.states = states;
    }

    @Override
    public BotState decideOnState(Match match)
    {
        int minimumAmountOfCards = Math.min(7, match.startingLoadout().size() * 3/5);
        Player currentPlayer = match.activePlayerByID(match.currentTurn());
        int playerProgress = match.currentPlayerPosition().progress();
        int maxProgress = match.board().maxProgress();

		if(currentPlayer.handSize() < minimumAmountOfCards
                && playerProgress <= (maxProgress - (maxProgress/3)))
        {
            return new WaitingState();
        }
        return new GainState();
    }

    @Override
    public List<BotState> states()
    {
        return states;
    }
}
