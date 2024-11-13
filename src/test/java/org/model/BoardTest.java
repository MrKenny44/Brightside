package org.model;

import org.model.cards.*;

import org.junit.jupiter.api.Test;
import org.model.entities.Ship;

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
	moving_forward_by_1_moves_the_ship_of_the_given_playerID_by_1_unit_of_progress()
	{
		var forwardBy1 = (Card) new ForwardCard();
		var board = new Board()
				.putEntity(new Coordinate(1,2), new Ship(1))
				.afterMove(forwardBy1, 1);

		assertTrue(board.at(new Coordinate(1,2)).isEmpty());
		assertTrue(board.at(new Coordinate(2,2)).get().isShip(1));
	}



}
