package org.model.player.strategy.move_tree;

import org.model.player.strategy.BotStrategy;
import org.model.match.MatchSimulation;

/**
 * Der MoveTreeBuilder ermöglicht es einen {@link MoveTree} mit verschiedenen Optimierungsparametern
 * zu erstellen.
 *
 * <p>Dafür verwendet diese Klasse das <strong>Builder Pattern</strong>.
 * Verkettete Komponentenaufrufe ermöglichen eine dynamische Erstellung.</p>
 */
public class MoveTreeBuilder
{
	private int minimumScore = -10; /// min. Score damit der Tree einen weiteren Knoten erzeugt.
	private int decisionThreshold = 1; /// min. Score damit ein Move ausgespielt wird
	private int maxNumberOfSequentialMoves = 7; /// Maximale Anzahl an Moves die gespielt werden
	private int timeoutS = 10; ///Timeout in Sekunden, nach dem Tree-build abgebrochen wird

	/**
	 * Finale Erstellung des MoveTree
	 * @param matchSimulation Grundlegender simulierter Match-Zustand, nach dem
	 *                           Züge erstellt werden.
	 * @param botStrategy Bot-Strategie, welche zur Bewertung der Züge verwendet wird.
	 * @return fertiger aufgebauter {@link MoveTree}.
	 */
	public MoveTree build(MatchSimulation matchSimulation, BotStrategy botStrategy)
	{
		MoveTree moveTree = new MoveTree(botStrategy, maxNumberOfSequentialMoves,
			minimumScore, decisionThreshold);
		moveTree.startTimer(timeoutS);
		moveTree.buildTree(moveTree.root, matchSimulation);
		return moveTree;
	}

	/**
	 * initialer Minimalscore, damit ein weiterer Baumknoten erstellt wird
	 * @param minimumScore minimaler Score
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withMinimumScore(int minimumScore)
	{
		this.minimumScore = minimumScore;
		return this;
	}

	/**
	 * mindest Score, damit eine Kette an Spielzügen als "beste Entscheidung" zurückgegeben wird.
	 * @param decisionThreshold Schwellwert, um mindestens einen Zug auszuspielen.
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withDecisionThreshold(int decisionThreshold)
	{
		this.decisionThreshold = decisionThreshold;
		return this;
	}

	/**
	 * Maximale Anzahl an Zügen, die hintereinander ausgespielt werden.
	 * @param maxNumberOfSequentialMoves Maximum an sequentiell spielbaren Spielzügen.
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withMaxSequentialMoves(int maxNumberOfSequentialMoves)
	{
		this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
		return this;
	}

	/**
	 * Zeitliche Begrenzung festlegen, nach der der weitere Aufbau des Baums gestoppt wird.
	 * @param timeoutSeconds Timeout in Sekunden, nachdem Tree-Build abgebrochen wird.
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withTimeoutAfter(int timeoutSeconds)
	{
		this.timeoutS = timeoutSeconds;
		return this;
	}

}
