package org.model.player.strategy.evaluation_utils;

import org.model.board.Coordinate;
import org.model.board.GameBoard;
import org.model.match.MatchSimulation;
import org.model.moves.*;

public final class MoveUtils
{

	private MoveUtils()
	{

	}

	public static Coordinate[] targetsOf(Move move, MatchSimulation sim)
	{
		Coordinate playerPos = sim.currentPlayerPosition();

		return switch (move)
		{
			case ForwardMove m -> m.getTargets(playerPos);
			case BroadsideMove m -> single(m.getTarget(playerPos, sim.getBoard()));
			case HookMove m -> single(m.getTarget());
			case LayMinesMove m -> m.getTargets();
			case ManeuverMove m -> single(m.getTarget());
			case RamMove m -> single(m.getTarget());
			case SteerMove m -> single(m.getTarget());
			case CheatSkipToFinishLine _ -> new Coordinate[0];
		};
	}

	private static Coordinate[] single(Coordinate target)
	{
		return new Coordinate[]{ target };
	}

	public static boolean isWinningMove(MatchSimulation preMove, MatchSimulation postMove)
	{
		var ownID = preMove.getCurrentPlayer();
		return !preMove.getWinnerIDs().contains(ownID) && postMove.getWinnerIDs().contains(ownID);
	}

	public static boolean moveIsResponsibleForEnemyWin(MatchSimulation preMove,
													   MatchSimulation postMove)
	{
		return !isWinningMove(preMove, postMove)
			&& postMove.getWinnerIDs().size() > preMove.getWinnerIDs().size();
	}
}