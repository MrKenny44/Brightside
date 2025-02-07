package org.model.moves;

import org.model.board.Board;


public interface Move {

    Board playOn(Board board, int playerID);

}
