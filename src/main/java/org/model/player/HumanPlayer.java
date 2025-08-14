package org.model.player;

import org.model.match.Loadout;

public class HumanPlayer implements Player
{

    private final int playerID;
    private Loadout loadout;
    private String name = "NO_NAME";

    public HumanPlayer(int playerID, Loadout loadout)
    {
        this.loadout = loadout;
        this.playerID = playerID;
    }

    public HumanPlayer(int playerID)
    {
        this.playerID = playerID;
    }

    public int getPlayerID()
    {
        return playerID;
    }

    public Loadout loadout()
    {
        return loadout;
    }

    public void setLoadout(Loadout loadout)
    {
        this.loadout = loadout;
    }

    @Override
    public String name()
    {
        return name;
    }

    @Override
    public void setName(String name)
    {
        this.name = name;
    }

}
