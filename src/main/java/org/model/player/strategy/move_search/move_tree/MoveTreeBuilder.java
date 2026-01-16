package org.model.player.strategy.move_search.move_tree;

/**
 * Der MoveTreeBuilder ermöglicht es einen {@link MoveTree} mit verschiedenen Optimierungsparametern
 * zu erstellen.
 *
 * <p>Dafür verwendet diese Klasse das <strong>Builder Pattern</strong>.
 * Verkettete Komponentenaufrufe ermöglichen eine dynamische Erstellung.</p>
 */
public class MoveTreeBuilder
{
	private int minimumScore = -10; // min. Score damit der Tree einen weiteren Knoten erzeugt.
	private double adaptiveMinScoreFactor = 1.0; // Multiplikator des adaptiven Mindestscores.
	private int decisionThreshold = 1; // min. Score damit ein Move ausgespielt wird
	private int maxNumberOfSequentialMoves = 7; // Maximale Anzahl an Moves die gespielt werden
	private int timeoutS = 10; // Timeout in Sekunden, nach dem Tree-build abgebrochen wird

	/**
	 * Finale Erstellung des MoveTree
	 * @return {@link MoveTree} Objekt
	 */
	public MoveTree build()
	{
		return new MoveTree(maxNumberOfSequentialMoves,
			minimumScore, adaptiveMinScoreFactor, decisionThreshold, timeoutS);
	}

	/**
	 * Initialer Minimalscore, damit ein weiterer Baumknoten erstellt wird
	 * @param minimumScore minimaler Score
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withMinimumScore(int minimumScore)
	{
		this.minimumScore = minimumScore;
		return this;
	}

	/**
	 * Multiplikator für die Steigerung der Mindestscore-Anforderung pro Baumtiefe
	 * @param factor Multiplikator Wert
	 * @return MoveTreeBuilder-Komponente
	 */
	public MoveTreeBuilder withAdaptiveMinScoreFactor(double factor)
	{
		this.adaptiveMinScoreFactor = factor;
		return this;
	}

	/**
	 * Mindestscore, damit eine Kette an Spielzügen als "beste Entscheidung" zurückgegeben wird.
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
