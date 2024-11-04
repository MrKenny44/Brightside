package org.model;
/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public class Ship implements Entity {
  
  // start attributes
  private int playerID;
  // end attributes
  
  // start methods
  public int getPlayerID() {
    return playerID;
  }

  public void setPlayerID(int playerIDNew) {
    playerID = playerIDNew;
  }

  // end methods
} // end of Ship
