package org.model.player.strategy.move_search;

import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.moves.IncompleteMove;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.BotEstimation;
import org.model.player.strategy.BotStrategy;

import java.util.List;

public interface MoveSearch
{

	BotEstimation optimalMoveSequence(
		BotStrategy baseStrategy,
		List<IncompleteMove> moveBase,
		MatchSimulation matchState);

	default MatchSimulation simulateState(Match original)
	{
		return new MatchSimulation(original);
	}

	default List<IncompleteMove> allPossiblesAt(MatchSimulation state)
	{
		return state.createCurrentlyExecutableMoves();
	}

	default Move createCompleteMove(IncompleteMove moveComponents)
	{
		return MoveFactory
			.produceMove(moveComponents.chosenCard().orElseThrow(), moveComponents.targets());
	}

}
