package org.model.player;

import org.model.match.Loadout;
import org.model.match.Match;
import org.model.moves.Move;
import org.model.player.strategy.BotStrategy;

import java.util.List;

public class ClosedBot implements ComputerPlayer{

    private final int playerID;
    private Loadout loadout;
    private final BotStrategy strategy;

    public ClosedBot(int playerID, Loadout loadout, BotStrategy strategy) {
        this.playerID = playerID;
        this.loadout = loadout;
        this.strategy = strategy;
    }

    @Override
    public int getPlayerID() {
        return playerID;
    }

    @Override
    public Loadout getLoadout() {
        return loadout;
    }

    @Override
    public void setLoadout(Loadout loadout) {
        this.loadout = loadout;
    }

    @Override
    public List<Move> getOptimalMoves(Match match) {
        return strategy.findOptimalMoveSequence(match);
    }
}
