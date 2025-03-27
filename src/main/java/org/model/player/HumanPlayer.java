package org.model.player;

import org.model.match.Loadout;

public class HumanPlayer implements Player {

    private final int playerID;
    private Loadout loadout;

    public HumanPlayer(int playerID, Loadout loadout)
    {
        this.loadout = loadout;
        this.playerID = playerID;
    }

    public int getPlayerID() {
        return playerID;
    }

    public Loadout getLoadout() {
        return loadout;
    }

    public void setLoadout(Loadout loadout) {
        this.loadout = loadout;
    }

}
