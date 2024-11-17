package org.model;

import org.model.entities.Rock;
import org.model.entities.Ship;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BoardTest
{
	@Test void
	generating_a_new_board_instantiates_all_its_fields_to_be_empty()
	{
		var board = new Board();
		assertTrue(board.isEmpty());
	}

	@Test void
	preparing_a_board_for_play_puts_three_ships_on_the_second_through_fourth_field_on_the_lowest_progress_position()
	{
		var board = new Board();
		board = board.prepared();
		assertTrue(board.at(new Coordinate(2,1)).get().isShip());
		assertTrue(board.at(new Coordinate(3,1)).get().isShip());
		assertTrue(board.at(new Coordinate(4,1)).get().isShip());
		assertTrue(board.at(new Coordinate(2,3)).isEmpty());
	}

	@Test void
	moving_forward_moves_the_ship_of_the_given_playerID_by_1_unit_of_progress()
	{
		var movementOrigin = new Coordinate(1,2);
		var movementTarget = new Coordinate(1,3);

		var board_success = new Board()
				.putEntity(movementOrigin, new Ship(1))
				.afterMoving(1, Movement.FORWARD);

		var boardAfterMoving = board_success.e1();
		var moveWasSuccessful = board_success.e2();

		assertTrue(boardAfterMoving.at(movementOrigin).isEmpty());
		assertTrue(boardAfterMoving.at(movementTarget).get().isShip(1));
		assertTrue(moveWasSuccessful);
	}

	@Test void
	trying_to_move_a_ship_to_the_position_of_another_ship_fails_and_does_not_change_the_board()
	{
		var ship1Position = new Coordinate(3,4);
		var ship2Position = new Coordinate(4,4);

		var board_success = new Board()
				.putEntity(ship1Position, new Ship(1))
				.putEntity(ship2Position, new Ship(2))
				.afterMoving(1, Movement.RIGHT);

		var boardAfterAttempt = board_success.e1();
		var moveWasSuccessful = board_success.e2();

		assertTrue(boardAfterAttempt.at(ship1Position).get().isShip(1));
		assertTrue(boardAfterAttempt.at(ship2Position).get().isShip(2));
		assertFalse(moveWasSuccessful);
	}

	@Test void
	trying_to_move_a_ship_off_of_a_board_fails_and_does_not_change_the_board()
	{
		var boardWithShipsInCorners =
				new Board()
						.putEntity(new Coordinate(1,1), new Ship(1))
						.putEntity(new Coordinate(1,10), new Ship(2))
						.putEntity(new Coordinate(5,10), new Ship(3))
						.putEntity(new Coordinate(5,1), new Ship(4));

		var couldMoveThroughLowerLeftCorner = boardWithShipsInCorners
				.afterMoving(1, Movement.BACKWARD_LEFT).e2();
		var couldMoveThroughUpperLeftCorner = boardWithShipsInCorners
				.afterMoving(2, Movement.FORWARD_LEFT).e2();
		var couldMoveThroughUpperRightCorner = boardWithShipsInCorners
				.afterMoving(3, Movement.FORWARD_RIGHT).e2();
		var couldMoveThroughLowerRightCorner = boardWithShipsInCorners
				.afterMoving(4, Movement.BACKWARD_RIGHT).e2();

		assertFalse(couldMoveThroughLowerLeftCorner);
		assertFalse(couldMoveThroughUpperLeftCorner);
		assertFalse(couldMoveThroughUpperRightCorner);
		assertFalse(couldMoveThroughLowerRightCorner);

	}

	@Test void
	trying_to_put_a_rock_on_the_base_line_fails_and_does_not_change_the_board()
	{
		var boardAfterAttempt = new Board()
				.putEntity(new Coordinate(1,3), new Rock());

		assertTrue(boardAfterAttempt.at(new Coordinate(1,3)).isEmpty());
	}

}
