package org.controller;

import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Setup;

import static org.junit.jupiter.api.Assertions.*;

class IncompleteMoveTest
{
	@Test
	void at_instantiation_no_card_is_chosen()
	{
		var incompleteMove = new IncompleteMove();
		assertTrue(incompleteMove.chosenCard().isEmpty());
	}

	@Test
	void at_instantiation_no_targets_are_chosen()
	{
		var incompleteMove = new IncompleteMove();
		var targets = incompleteMove.targets();
		assertEquals(0, targets.length);
	}

	@Test
	void a_forward_one_move_is_complete_without_choosing_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new ForwardOne());
		assertEquals(0, incompleteMove.totalRequiredTargets());
		assertEquals(0, incompleteMove.stillRequiredTargets());
		assertTrue(incompleteMove.isNowComplete());
	}

	@Test
	void a_forward_two_move_is_complete_without_choosing_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new ForwardTwo());
		assertEquals(0, incompleteMove.totalRequiredTargets());
		assertEquals(0, incompleteMove.stillRequiredTargets());
		assertTrue(incompleteMove.isNowComplete());
	}

	@Test
	void a_broadside_left_move_is_complete_without_choosing_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new BroadsideLeft());
		assertEquals(0, incompleteMove.totalRequiredTargets());
		assertEquals(0, incompleteMove.stillRequiredTargets());
		assertTrue(incompleteMove.isNowComplete());
	}

	@Test
	void a_broadside_right_move_is_complete_without_choosing_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new BroadsideRight());
		assertEquals(0, incompleteMove.totalRequiredTargets());
		assertEquals(0, incompleteMove.stillRequiredTargets());
		assertTrue(incompleteMove.isNowComplete());
	}

	@Test
	void a_steer_move_needs_one_target_to_be_complete()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Steer());
		assertEquals(1, incompleteMove.totalRequiredTargets());
		assertEquals(1, incompleteMove.stillRequiredTargets());
		assertFalse(incompleteMove.isNowComplete());
	}

	@Test
	void a_hook_move_needs_one_target_to_be_complete()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Hook());
		assertEquals(1, incompleteMove.totalRequiredTargets());
		assertEquals(1, incompleteMove.stillRequiredTargets());
		assertFalse(incompleteMove.isNowComplete());
	}

	@Test
	void a_ram_move_needs_one_target_to_be_complete()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Ram());
		assertEquals(1, incompleteMove.totalRequiredTargets());
		assertEquals(1, incompleteMove.stillRequiredTargets());
		assertFalse(incompleteMove.isNowComplete());
	}

	@Test
	void a_maneuver_move_needs_one_target_to_be_complete()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Maneuver());
		assertEquals(1, incompleteMove.totalRequiredTargets());
		assertEquals(1, incompleteMove.stillRequiredTargets());
		assertFalse(incompleteMove.isNowComplete());
	}

	@Test
	void a_lay_mines_move_needs_one_target_to_be_complete()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new LayMines());
		assertEquals(2, incompleteMove.totalRequiredTargets());
		assertEquals(2, incompleteMove.stillRequiredTargets());
		assertFalse(incompleteMove.isNowComplete());
	}

	@Test
	void choosing_a_target_counts_towards_the_needed_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Steer());
		incompleteMove.setOrUnsetTarget(new Coordinate(2,2));
		assertEquals(0,incompleteMove.stillRequiredTargets());
		assertEquals(1, incompleteMove.totalRequiredTargets());
	}

	@Test
	void choosing_an_already_chosen_target_unchooses_it()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new LayMines());
		incompleteMove.setOrUnsetTarget(new Coordinate(4,4));
		incompleteMove.setOrUnsetTarget(new Coordinate(4,4));
		assertEquals(2,incompleteMove.stillRequiredTargets());
		assertEquals(2, incompleteMove.totalRequiredTargets());
	}

	@Test
	void when_a_move_has_all_needed_targets_no_new_targets_can_be_chosen()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Steer());
		incompleteMove.setOrUnsetTarget(new Coordinate(4,4));
		incompleteMove.setOrUnsetTarget(new Coordinate(2,4));
		assertEquals(0,incompleteMove.stillRequiredTargets());
		assertEquals(1, incompleteMove.totalRequiredTargets());
	}

	@Test
	void when_a_move_has_all_needed_targets_new_targets_do_displace_prior_targets()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.chooseCard(new Steer());
		Coordinate c = new Coordinate(4,4);
		incompleteMove.setOrUnsetTarget(c);
		incompleteMove.setOrUnsetTarget(new Coordinate(2,4));
		assertEquals(c,incompleteMove.targets()[0]);
	}

	@Test
	void when_trying_to_choose_a_target_but_no_card_then_the_target_is_not_chosen()
	{
		var incompleteMove = new IncompleteMove();
		incompleteMove.setOrUnsetTarget(new Coordinate(4,4));

		assertEquals(0,incompleteMove.targets().length);
	}
	//Welche Karte?
	//Welche Ziele
}
