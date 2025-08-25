package org.model.player.strategy;

import com.google.gson.JsonParser;
import org.controller.IncompleteMove;
import org.model.board.Coordinate;
import org.model.board.Board;
import org.model.cards.Card;
import org.model.cards.LayMines;
import org.model.entities.Entity;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.saveload.SlotSave;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchSimulation
{


    Match simulation;

    public void createSimulation(Match match)
    {
        SlotSave slotSave = new SlotSave();
        String matchJson = slotSave.serialize(match);
        simulation = slotSave.deserialize(JsonParser.parseString(matchJson));
    }

    public void executeMove(Card played, Move move)
    {
        Card actualCard = findEquivalentCard(played);
        if(actualCard != null)
        {
            simulation.executeMove(move);
            simulation.activePlayerByID(simulation.currentTurn())
                    .loadout()
                    .playCard(actualCard);
        }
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

    /*public Map<Card, List<Move>> createMoveMap()
    {
        Map<Card, List<Move>> moveMap = new HashMap<>();
        MoveFactory mf = new MoveFactory();
        List<Card> hand = simulation.activePlayerByID(simulation.currentTurn())
                .loadout()
                .hand();
        if(hand == null || hand.isEmpty())
        {
            return moveMap;
        }
        for (Card c : hand)
        {
            List<Move> moves = new ArrayList<>();
            List<Coordinate> possibleTargets = getPossibleTargets(c);
            if(c.getClass().equals(LayMines.class))
            {
                for (int i = 0; i < possibleTargets.size()-1; i = i+2)
                {
                    Move move = mf.produceMove(c,
                            new Coordinate[]{possibleTargets.get(i),
                            possibleTargets.get(i+1)});
                    moves.add(move);
                }
            }
            else
            {
                for(Coordinate coord : possibleTargets)
                {
                    Move move = mf.produceMove(c, new Coordinate[]{coord});
                    moves.add(move);
                }
            }
            moveMap.put(c, moves);
        }
        return moveMap;
    }

    public List<Move> extractMovesFromMap(Map<Card, List<Move>> moveMap)
    {
        List<Move> moves = new ArrayList<>();
        for (Card c : moveMap.keySet())
        {
            moves.addAll(moveMap.get(c));
        }
        return moves;
    }*/

    private Card findEquivalentCard(Card played)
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
