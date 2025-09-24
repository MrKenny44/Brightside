package org.model.match;

import com.google.gson.JsonParser;
import org.de_serialization.DeSerializer;
import org.model.moves.IncompleteMove;
import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.moves.Move;
import org.saveload.FileSystemPersistence;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

public class MatchSimulation
{


    Match simulation;

    public void createSimulation(Match match)
    {
        var deSerializer = new DeSerializer();
        String matchJson = deSerializer.serialize(match);
        simulation = deSerializer.deserialize(JsonParser.parseString(matchJson));
    }

    public void executeMove(Card played, Move move)
    {
        Optional<Card> actualCard = findEquivalentCard(played);
		actualCard.ifPresent(card -> simulation.executeCheatMove(card, move));
    }

    private List<Coordinate> getPossibleTargets(Card c)
    {
        return c.possibleTargets(simulation.board(),
                simulation.currentPlayerPosition(),
                simulation.currentTurn());
    }

    public Match getSimulation()
    {
        return simulation;
    }


    public List<IncompleteMove> createMoveComponentsList()
    {
        List<IncompleteMove> moveComps = new ArrayList<>();
        List<Card> playerHand = simulation.activePlayerByID(simulation.currentTurn()).hand();
        if(simulation.currentPlayerHandSize() == 0)
        {
            return moveComps;
        }
        for (Card c : playerHand)
        {
            IncompleteMove move = new IncompleteMove();
            move.chooseCard(c);
            int possibleTargets = getPossibleTargets(c).size();
            for (int i = 0; i < possibleTargets; i++)
            {
                if(move.stillRequiredTargets() > 0)
                {
                    move.setOrUnsetTarget(getPossibleTargets(c).get(i));
                }

                if(move.isNowComplete())
                {
                    moveComps.add(move);
                    if(i < possibleTargets - 1)
                    {
                        move = new IncompleteMove();
                        move.chooseCard(c);
                    }
                }
            }
        }
        return moveComps;
    }

    private Optional<Card> findEquivalentCard(Card played)
    {
        return simulation
            .activePlayerByID(simulation
            .currentTurn())
            .loadout()
            .findEquivalentCard(played);
    }

    public int getCurrentPlayer()
    {
        return simulation.currentTurn();
    }

    public Coordinate getCurrentPlayerPosition()
    {
        return simulation.currentPlayerPosition();
    }

    public Board getBoard()
    {
        return simulation.board();
    }

    public HashMap<Coordinate, Entity> getBoardLayout()
    {
        return getBoard().boardLayout();
    }

    public int getActivePlayerAmount()
    {
        return simulation.activePlayers().size();
    }

    public int getShipID(Coordinate coordinate)
    {
        if (!getBoardLayout().containsKey(coordinate))
        {
            throw new RuntimeException("GameBoard layout does not contain coordinate");
        }
        if (!getBoardLayout().get(coordinate).isShip())
        {
            throw new RuntimeException("No ship placed at given coordinate");
        }
        else
        {
            return ((Ship) getBoardLayout().get(coordinate)).playerID();
        }
    }

    public Coordinate findShip(int playerID)
    {
        return getBoard().findShip(playerID).e1();
    }

}
