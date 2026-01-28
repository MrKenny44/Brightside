package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
import org.model.player.strategy.move_search.MoveSearch;

import java.util.List;

/**
 * <p>BotStrategy definiert ein Verhaltensmuster für einen Computergegner. Dabei sollen Spielzüge
 * simuliert und anschließend von der Strategie nach in ihr definiertem (positivem und negativem
 * Verhalten) ausgewertet werden. </p>
 *
 * <p>Dieses Interface verwendet das <strong>Strategy Entwurfsmuster</strong>. Klassen definieren
 * unterschiedliche Verhaltens-Strategien auf dem Spielfeld.</p>
 */
public interface BotStrategy
{

	/**
	 * evaluiert simulierte Spielzüge anhand eines VorherNachher Vergleichs der Simulationen.
	 * @param move simulierter Spielzug
	 * @param preMove simulierter Match-Zustand vor Ausführung des Spielzugs
	 * @param postMove simulierter Match-Zustand nach Ausführung des Spielzugs
	 * @return Bewertungszahl des simulierten Spielzugs als {@link Score}.
	 */
    Score evaluateMove(Move move, MatchSimulation preMove, MatchSimulation postMove);

	/**
	 * <p>Beschneidet die übergebene Liste an Kandidaten-Zügen für die weitere Evaluierung.</p>
	 *
	 * <p>Diese Methode dient als Vorfilter vor dem Aufbau der gewählten
	 * {@link MoveSearch} Implementierung und ermöglicht es
	 * Evaluierungsstrategien, bestimmte gültige Züge bewusst von der weiteren Betrachtung
	 * auszuschließen, um den Suchraum zu reduzieren.</p>
	 *
	 * <p>Die Default-Implementierung nimmt keine Beschneidung vor und gibt die übergebene
	 * Kandidatenliste unverändert zurück.</p>
	 *
	 * <p>Es findet keine Regelprüfung, Bewertung oder Simulation von Zugfolgen statt.
	 * Alle übergebenen Züge werden als bereits ausführbar angenommen.</p>
	 *
	 * @param candidates
	 *     Liste aller aktuell ausführbaren Züge des Spielers
	 * @param simulatedState
	 *     Simulierter Spielzustand, für den die Züge bewertet werden sollen
	 * @return
	 *     Die (ggf. reduzierte) Liste der Züge, die für die weitere Evaluierung
	 *     berücksichtigt werden sollen
	 */
    default List<IncompleteMove> pruneMoves(List<IncompleteMove> candidates,
											MatchSimulation simulatedState)
    {
        return candidates;
    }

}
