package org.model;
import java.util.List;
/**
 *
 * Description
 *
 * @version 1.0 from 22.10.2024
 * @author
 */

public class Match {

  // start attributes
  private Player currentPlayer;
  private Board board;
  private List<Player> players ;
  // end attributes

  public Match(Board board, List<Player> players) {
    this.board = board;
    this.players = players;
    this.currentPlayer = this.players.get(0);
  }

  // start methods

  private int afterPlaying() {
    // TODO add your code here
    return 0;
  }

  public Player getCurrentPlayer() {
    return currentPlayer;
  }

  // end methods
} // end of Match