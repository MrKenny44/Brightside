package org.model;

import org.model.Cards.Card;
import org.model.Loadout;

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

  public Player(int playerID, Loadout loadout) {
    this.playerID = playerID;
    this.loadout = loadout;
  }

  // start methods
  public int getPlayerID() {
    return playerID;
  }

  private Card chooseCard(int cardNumber) {
    // TODO add your code here
    return null;
  }

  public Loadout getLoadout() {
    return loadout;
  }

  // end methods
} // end of Player