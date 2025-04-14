package org.model.player.strategy;

import com.google.gson.JsonParser;
import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.cards.Card;
import org.model.cards.LayMines;
import org.model.match.Match;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.saveload.SlotSave;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MatchSimulation {


    Match simulation;

    public void createSimulation(Match match) {
        SlotSave slotSave = new SlotSave();
        String matchJson = slotSave.serialize(match);
        simulation = slotSave.deserialize(JsonParser.parseString(matchJson));
    }

    public void executeMove(Card played, Move move) {
        Card actualCard = findEquivalentCard(played);
        if(actualCard != null) {
            simulation.executeMove(move);
            simulation.findPlayerInActives(simulation.getCurrentPlayer())
                    .getLoadout()
                    .playCard(actualCard);
        }
    }

    private List<Coordinate> getPossibleTargets(Card c)
    {
        return c.possibleTargets(simulation.getBoard(),
                simulation.getCurrentPlayerPosition(),
                simulation.getCurrentPlayer());
    }

    public Match getSimulation() {
        return simulation;
    }




    public Map<Card, List<Move>> createMoveMap()
    {
        Map<Card, List<Move>> moveMap = new HashMap<>();
        MoveFactory mf = new MoveFactory();
        List<Card> hand = simulation.findPlayerInActives(simulation.getCurrentPlayer())
                .getLoadout()
                .getHand();
        if(hand == null || hand.isEmpty()) {
            return moveMap;
        }
        for (Card c : hand) {
            List<Move> moves = new ArrayList<>();
            List<Coordinate> possibleTargets = getPossibleTargets(c);
            if(c.getClass().equals(LayMines.class))
            {
                for (int i = 0; i < possibleTargets.size()-1; i = i+2)
                {
                    Move move = mf.produceMove(c, new Coordinate[]{possibleTargets.get(i), possibleTargets.get(i+1)});
                    moves.add(move);
                }
            } else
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
        for (Card c : moveMap.keySet()) {
            moves.addAll(moveMap.get(c));
        }
        return moves;
    }

    private Card findEquivalentCard(Card played) {
        for (Card c : simulation.findPlayerInActives(simulation.getCurrentPlayer())
                .getLoadout()
                .getHand())
        {
            if(c.getClass().equals(played.getClass()))
            {
                return c;
            }
        }
        return null;
    }

    public int getCurrentPlayer()
    {
        return simulation.getCurrentPlayer();
    }

    public Coordinate getCurrentPlayerPosition()
    {
        return simulation.getCurrentPlayerPosition();
    }

    public MoveResolver getBoard()
    {
        return simulation.getBoard();
    }
}
