package org.model;

import org.model.cards.*;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author
 */

public class Player {

  // start attributes
  private int playerID;
  private Loadout loadout;
  // end attributes

  /*public Player(int playerID)
  {
    this.playerID = playerID;
  }*/

  public Player(int playerID, Loadout loadout)
  {
    this.loadout = loadout;
    this.playerID = playerID;
  }

  // start methods
  public int getPlayerID() {
    return playerID;
  }

  private Card chooseCard(int cardNumber)
  {
    return this.loadout.chooseCard(cardNumber);
  }

  public Loadout getLoadout() {
    return loadout;
  }

  public void setLoadout(Loadout loadout) {
    this.loadout = loadout;
  }

  // end methods
} // end of Player