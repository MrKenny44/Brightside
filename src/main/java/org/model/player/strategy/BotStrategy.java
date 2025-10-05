package org.model.player.strategy;

import org.model.moves.IncompleteMove;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.Move;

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
	 * Ermitteln des optimalen Verhaltens für die Computergegner anhand eines aktuellen
	 * Match-Zustandes.
	 * @param match Aktueller Zustand des Matches.
	 * @return Sequenz an Spielzügen, die final von dem Computergegner ausgespielt werden.
	 */
    List<IncompleteMove> findOptimalMoveSequence(Match match);

	/**
	 * evaluiert simulierte Spielzüge anhand eines VorherNachher Vergleichs der Simulationen.
	 * @param move simulierter Spielzug
	 * @param previous simulierter Match-Zustand vor Ausführung des Spielzugs
	 * @param current simulierter Match-Zustand nach Ausführung des Spielzugs
	 * @return Bewertungszahl des simulierten Spielzugs, um die Performance des Moves einzuordnen.
	 */
    int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current);

	/**
	 * Herausfiltern von bestimmten Umsetzungen des {@link org.model.moves.LayMinesMove}, wenn es
	 * vorher bereits klar ist, dass diese Züge der Strategie nicht dienen.
	 * Findet vor allem Anwendung in Strategien, welche
	 * {@link org.model.player.strategy.move_tree.MoveTree} als Grundlage verwenden, da die Anzahl
	 * dieser Art Moves mit steigender Spielfeldgröße stark skaliert (Performance-Filterung).
	 * @param all Alle möglichen Spielzüge des Spielers.
	 * @param simulation Aktuelles simuliertes Match.
	 * @return Alle LayMinesMoves, die nicht weiter betrachtet werden sollen.
	 */
    default List<IncompleteMove> layMinesFilter(List<IncompleteMove> all,
                                                MatchSimulation simulation)
    {
        return List.of();
    }
}
