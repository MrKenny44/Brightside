package org.model.player.state_decision;


import org.model.match.Match;
import org.model.player.state.BotState;

import java.util.List;

/**
 * <p>StateDecider werden verwendet, um bei adaptiven Bots ({@link org.model.player.AdaptiveBot})
 * eine Vorauswahl zu treffen, welche Strategie in diesem Spielzug geeignet sein könnte. Damit
 * sind Computergegner nicht mehr in starren Strategien gefangen, sondern können ihr Verhalten
 * während des Spiels anpassen.</p>
 *
 * <p>Dieses Interface verwendet das <strong>Strategy Entwurfsmuster</strong>. Klassen definieren
 * Entscheidungsgrundlagen für das Wechseln von Bot-Zuständen.</p>
 */
public interface StateDecider
{
	/**
	 * BotState auf Grundlage eines Match-Zustandes festlegen.
	 * @param match Aktueller Zustand des Matches.
	 * @return festgelegter {@link BotState}.
	 */
    BotState decideOnState(Match match);

	/**
	 *
	 * @return Alle mögliche Zustände die angenommen werden sollen.
	 */
    List<BotState> states();
}
