package org.model.match;

import com.google.gson.JsonParser;
import org.de_serialization.DeSerializer;
import org.model.moves.BotMoveFactory;
import org.model.moves.IncompleteMove;
import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.Move;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * <p>Diese Klasse dient der Erstellung von Simulationen auf Basis eines existierenden
 * Match-Zustandes. Daher wird sie vor allem in Zusammenhang mit der Erstellung und Bewertung von
 * simulierten Computergegner-Zügen bzw. in der Erstellung von speziellen Test-Szenarien verwendet.
 * </p>
 */
public class MatchSimulation
{
    Match simulation;

	public MatchSimulation()
	{

	}

	public MatchSimulation(Match match)
	{
		this.simulation = match;
		createSimulation(match);
	}

    public void createSimulation(Match match)
    {
        var deSerializer = new DeSerializer();
        String matchJson = deSerializer.serialize(match, Match.class);
        simulation = deSerializer.deserialize(JsonParser.parseString(matchJson), Match.class);
    }

    public void executeMove(Card played, Move move)
    {
		if(currentPlayerIsHolding(played))
		{
			simulation.executeCheatMove(played, move);
		}
    }

    private List<Coordinate> getPossibleTargets(Card c)
    {
        return c.possibleTargets(simulation.board(),
                simulation.currentPlayerPosition(),
                simulation.currentTurnID());
    }

    public Match getSimulation()
    {
        return simulation;
    }


	/**
	 * @return Liste aller möglichen Züge, die ein Spieler in seiner Spielfeld-Position ausspielen
	 * kann.
	 */
    public List<IncompleteMove> createCurrentlyExecutableMoves()
    {
    	if(simulation.currentPlayerIsInactive())
		{
			return List.of();
		}

        List<IncompleteMove> moveComps = new ArrayList<>();
        List<Card> playerHand = simulation.currentPlayer().hand();
        if(simulation.currentPlayerHandSize() == 0)
        {
            return moveComps;
        }
        for (Card c : playerHand)
        {
			List<IncompleteMove> cardMoveComps = BotMoveFactory.produce(c, getPossibleTargets(c));
			moveComps.addAll(cardMoveComps);
        }
        return moveComps;
    }

    private boolean currentPlayerIsHolding(Card played)
    {
        return simulation
            .currentPlayer()
            .isHolding(played);
    }

    public int getCurrentPlayer()
    {
        return simulation.currentTurnID();
    }

    public Coordinate currentPlayerPosition()
    {
        return simulation.currentPlayerPosition();
    }

    public Board getBoard()
    {
        return simulation.board();
    }

    public List<Integer> getWinnerIDs()
	{
		return simulation.winnerIDs();
	}

    public Map<Coordinate, Entity> boardLayout()
    {
        return getBoard().boardLayout();
    }

    public int getActivePlayerAmount()
    {
        return simulation.activePlayerIDs().size();
    }

    public int getShipID(Coordinate coordinate)
    {
        if (!boardLayout().containsKey(coordinate))
        {
            throw new RuntimeException("GameBoard layout does not contain coordinate");
        }
        if (!boardLayout().get(coordinate).isShip())
        {
            throw new RuntimeException("No ship placed at given coordinate");
        }
        else
        {
            return ((Ship) boardLayout().get(coordinate)).playerID();
        }
    }

    public Coordinate findShip(int playerID)
    {
        return simulation.coordinateOfPlayer(playerID);
    }

    public void skipRound(int playerId)
    {
		do
		{
			simulation.endTurn();
		}
        while(getCurrentPlayer() != playerId);
    }

}
