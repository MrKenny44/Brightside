package org.model.cards;

import org.model.Board;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public interface Card {
  
  // start attributes
  // end attributes
  
  // start methods
  public Board playOn(Board board, int playerID);


  // end methods
} // end of Card
