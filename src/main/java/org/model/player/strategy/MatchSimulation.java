package org.model.player.strategy;

import com.google.gson.JsonParser;
import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.match.Match;
import org.model.moves.Move;
import org.saveload.SlotSave;

import java.util.List;

public class MatchSimulation {

    Match simulation;

    public void createSimulation(Match match) {
        SlotSave slotSave = new SlotSave();
        String matchJson = slotSave.serialize(match);
        simulation = slotSave.deserialize(JsonParser.parseString(matchJson));
    }

    public void executeMove(Move move) {
        simulation.executeMove(move);
    }

    public List<Coordinate> getPossibleTargets(Card c) {
        return c.possibleTargets(simulation.getBoard(),
                simulation.getCurrentPlayerPosition(),
                simulation.getCurrentPlayer());
    }

    public Match getSimulation() {
        return simulation;
    }
}
