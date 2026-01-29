/**
 * <p>Dieses Package enthält alle Klassen, die aus einer ausgespielten Karte einen Spielzug
 * konstruieren, der wiederum als <strong>Command</strong> an das {@link org.model.board.GameBoard}
 * ausgeliefert wird. Die {@link org.model.moves.Move} Objekte sind daher für das
 * <strong>Command Design Pattern</strong> relevant.
 *
 * <p>Weiterhin von besonderer Bedeutung in Bezug auf Design Patterns:
 * {@link org.model.moves.MoveFactory} (<strong>Factory Design Pattern</strong>),
 * {@link org.model.moves.BotMoveFactory} (<strong>Factory Design Pattern</strong>).</p>
 */
package org.model.moves;