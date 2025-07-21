package org.model.player;

import org.model.match.Loadout;

public interface Player
{

    int getPlayerID();

    Loadout loadout();

    void setLoadout(Loadout loadout);

    String name();

    void setName(String name);

}
