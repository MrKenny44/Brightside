package org.model.player;

import org.model.moves.IncompleteMove;
import org.model.match.Match;
import org.model.player.strategy.BotEstimation;
import org.util.T2;

import java.util.List;

/**
 * <p>Ein ComputerPlayer definiert die Schnittstelle eines {@link Player},
 * bei dem Züge automatisch ausgewählt und ohne Nutzerinteraktion ausgespielt werden.</p
 *
 * <p>Klassen dieses Interfaces verwenden für ihre das <strong>Strategy Entwurfsmuster</strong>.
 * Siehe hierzu {@link ClosedBot} und {@link AdaptiveBot}.</p>
 */
public interface ComputerPlayer extends Player
{
	/**
	 * Automatisches Auswählen von geeigneten Spielzügen
	 * @param match Aktueller Match-Zustand.
	 * @return Liste an Move-Komponenten, ermittelter Score der Sequenz, geplante Endposition
	 */
    BotEstimation getOptimalMoves(Match match);


    void setID(int id);
}
