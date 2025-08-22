package org.model.player.strategy.moveTree;

import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MatchSimulation;

public class MoveTreeBuilder
{
	private int minimumScore = -10; /// min. Score damit der Tree einen weiteren Knoten erzeugt.
	private int decisionThreshold = 1; /// min. Score damit ein Move ausgespielt wird
	private int maxNumberOfSequentialMoves = 7; /// Maximale Anzahl an Moves die gespielt werden
	private int timeoutS = 10; ///Timeout in Sekunden, nach dem Tree-build abgebrochen wird

	public MoveTree build(MatchSimulation matchSimulation, BotStrategy botStrategy)
	{
		MoveTree moveTree = new MoveTree(botStrategy, maxNumberOfSequentialMoves,
			minimumScore, decisionThreshold);
		moveTree.startTimer(timeoutS);
		moveTree.buildTree(moveTree.root, matchSimulation);
		return moveTree;
	}

	public MoveTreeBuilder withMinimumScore(int minimumScore)
	{
		this.minimumScore = minimumScore;
		return this;
	}

	public MoveTreeBuilder withdecisionThreshold(int decisionThreshold)
	{
		this.decisionThreshold = decisionThreshold;
		return this;
	}

	public MoveTreeBuilder withMaxSequentialMoves(int maxNumberOfSequentialMoves)
	{
		this.maxNumberOfSequentialMoves = maxNumberOfSequentialMoves;
		return this;
	}

	public MoveTreeBuilder withTimeoutAfter(int timeoutSeconds)
	{
		this.timeoutS = timeoutSeconds;
		return this;
	}








}
