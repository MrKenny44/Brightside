package org.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IncompleteMoveTest
{
	// Zu Begin keine Karte ausgewählt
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

	//Welche Karte?
	//Welche Ziele
}
