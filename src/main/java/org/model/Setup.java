package org.model;

import org.model.cards.Card;

import java.util.List;

/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author 
 */

public class Setup {

  Match makeMatch(int boardWith, int boardHeight, int playerCount, List<Card> cardSelection){
    Match match = new MatchBuilder()
            .withBoard(boardWith, boardHeight)
            .withCards(cardSelection)
            .withPlayers(playerCount)
            .withCurrentPlayer()
            .build();
    return match;
  }
  
  // start attributes
  private Match match;
  // end attributes
  
  // start methods

  // end methods
} // end of Setup
