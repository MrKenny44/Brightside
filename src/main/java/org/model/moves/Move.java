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
     * Ruft eine passende Routine auf dem {@link GameBoard} auf, die den übergebenen Command
     * (Spielzug) bedient.
     *
     * @param board Brett, auf dem der Spielzug stattfindet.
     * @param playerID ID des Spielers, der den Spielzug ausführt.
     * @return Aktualisiertes GameBoard nach Durchführung des Spielzugs.
     */
    GameBoard playOn(GameBoard board, int playerID);

    String transcribe();

	MoveResult canPlayOn(GameBoard board, int playerID);

}
