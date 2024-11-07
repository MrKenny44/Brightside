package org.model;

import org.model.Cards.Card;

import java.util.List;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public class Board {
  
  // start attributes
  private Field fields;
  private Coordinate coordinates;
  // end attributes
  
  // start methods
  private Field at(Coordinate coordinate) {
    // TODO add your code here
     return null;
  }

  private Board afterPlaying(int playerID, Card Card) {
    // TODO add your code here
     return null;
  }

  private Board afterMoving(int playerID, Coordinate coordinate) {
    // TODO add your code here
     return null;
  }

  private Board afterLayingMines(int playerID, List<Coordinate> coordinates) {
    // TODO add your code here
     return null;
  }
  // end methods
} // end of Board
