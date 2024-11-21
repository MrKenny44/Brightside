package org.model.moves;

import org.model.Board;
import org.util.T2;

public interface Move {

    T2<Board, Boolean> playOn(Board board, int playerID);

}
