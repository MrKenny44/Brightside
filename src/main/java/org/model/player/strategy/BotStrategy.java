package org.model.player.strategy;

import org.model.board.Coordinate;
import org.model.moves.IncompleteMove;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.Move;
import org.model.player.strategy.move_tree.MoveTree;
import org.model.player.strategy.move_tree.MoveTreeBuilder;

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
	 * @return Planung des Verhaltens eines Bots ({@link BotEstimation})
	 */
    default BotEstimation findOptimalMoveSequence(Match match)
	{
		MatchSimulation matchSimulation = new MatchSimulation();
		matchSimulation.createSimulation(match);
		MoveTree moveTree = new MoveTreeBuilder()
			.build(matchSimulation, this);
		List<IncompleteMove> moves = moveTree.findSmartestMoves();
		int score = moveTree.highestScoreNode().score();
		Coordinate endPosition = moveTree.highestScoreNode().endPosition();
		if(endPosition == null)
		{
			endPosition = match.currentPlayerPosition();
		}
		return new BotEstimation(score, moves, endPosition);
	}

	/**
	 * evaluiert simulierte Spielzüge anhand eines VorherNachher Vergleichs der Simulationen.
	 * @param move simulierter Spielzug
	 * @param previous simulierter Match-Zustand vor Ausführung des Spielzugs
	 * @param current simulierter Match-Zustand nach Ausführung des Spielzugs
	 * @return Bewertungszahl des simulierten Spielzugs, um die Performance des Moves einzuordnen.
	 */
    int evaluateMove(Move move, MatchSimulation previous, MatchSimulation current);

	/**
	 * Herausfiltern von bestimmten {@link org.model.moves.LayMinesMove}, wenn es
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
