package org.model.moves;

import org.model.board.GameBoard;
import org.model.board.MoveResult;

/**
 *<p>Dieses Interface wird verwendet, um einen Spielzug aus einer gespielten Karte zu erstellen.</p>
 *
 * <p>Teil des <strong>Command Entwurfsmusters</strong>: Produkte sind Commands
 * an das {@link GameBoard}.</p>
 */
public sealed interface Move
    permits BroadsideMove,
        ForwardMove,
        HookMove,
        LayMinesMove,
        ManeuverMove,
        RamMove,
        SteerMove,
		CheatSkipToFinishLine
{
    /**
     * Veranlasst auf einem {@link GameBoard} den in dieser Klasse definierten Spielzug, wenn dieser
     * regelkonform ist.
     *
     * @param board Brett, auf dem der Spielzug stattfindet.
     * @param playerID ID des Spielers, der den Spielzug ausführt.
     * @return Aktualisiertes GameBoard nach Durchführung des Spielzugs.
     */
    GameBoard playOn(GameBoard board, int playerID);

    String transcribe();

	MoveResult canPlayOn(GameBoard board, int playerID);
}
