package org.model.moves;

import org.model.Board;
import org.util.T2;

public interface Move {

    Board playOn(Board board, int playerID);

}
