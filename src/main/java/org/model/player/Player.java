package org.model.player;

import org.model.match.Loadout;

public interface Player {

    int getPlayerID();

    Loadout getLoadout();

    void setLoadout(Loadout loadout);

}
