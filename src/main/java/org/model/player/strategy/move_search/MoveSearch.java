package org.model.player.strategy.move_search;

import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.IncompleteMove;
import org.model.player.strategy.BotEstimation;
import org.model.player.strategy.BotStrategy;

import java.util.List;

public interface MoveSearch
{

	BotEstimation optimalMoveSequence(
		BotStrategy baseStrategy,
		List<IncompleteMove> moveBase,
		MatchSimulation matchState);

	default MatchSimulation simulationState(Match original)
	{
		MatchSimulation simulation =  new MatchSimulation();
		simulation.createSimulation(original);
		return simulation;
	}

	default List<IncompleteMove> allPossiblesAt(MatchSimulation state)
	{
		return state.createCurrentlyExecutableMoves();
	}




}
