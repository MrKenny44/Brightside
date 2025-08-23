package org.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Ship;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchControllerTest
{

	private MatchController matchController;

	@BeforeEach
	void setUp()
	{
		matchController = new MatchController(
                new Setup().withRockSpawner(new InactiveRockSpawner()).build()
        );
	}

	@AfterEach
	void tearDown()
	{
		matchController = null;
	}


	@Test
	void at_the_beginning_no_card_and_no_targets_are_chosen()
	{
		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void the_number_of_required_targets_varies_according_to_type_of_card_that_was_chosen()
	{
		matchController.chooseCardAndExecuteIfReady(new LayMines());
		int targetCount = matchController.stillRequiredTargets();
		assertEquals(2, targetCount);
		assertEquals(LayMines.class, matchController.chosenCard().orElseThrow().getClass());

		matchController.chooseCardAndExecuteIfReady(new Steer());
		targetCount = matchController.stillRequiredTargets();
		assertEquals(1, targetCount);
		assertEquals(Steer.class, matchController.chosenCard().orElseThrow().getClass());

		matchController.chooseCardAndExecuteIfReady(new ForwardOne());
		targetCount = matchController.stillRequiredTargets();
		assertEquals(0, targetCount);
		assertTrue(matchController.chosenCard().isEmpty());
	}

	@Test
	void after_playing_broadside_left_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new BroadsideLeft());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void after_playing_broadside_right_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new BroadsideRight());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void after_playing_forward_one_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new ForwardOne());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void after_playing_a_valid_forward_two_move_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new ForwardTwo());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void after_playing_hook_and_choosing_a_valid_target_the_choice_of_card_and_targets_is_removed()
	{
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		Coordinate position = new Coordinate(currentPlayerPosition.lane() + 1, currentPlayerPosition.progress() + 2);
		matchController.placeEntity(position, new Ship(67));
		matchController.chooseCardAndExecuteIfReady(new Hook());
		matchController.chooseTargetAndExecuteMoveIfReady(position);

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void when_playing_lay_mines_and_choosing_two_valid_targets_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new LayMines());
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(1, currentPlayerPosition.progress() + 4));
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(2, currentPlayerPosition.progress() + 4));

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void when_playing_maneuver_and_choosing_valid_target_the_choice_of_card_and_targets_is_removed()
	{
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		matchController.placeEntity(
			new Coordinate(currentPlayerPosition.lane(),
			currentPlayerPosition.progress() + 1),
			new Ship(98));
		matchController.chooseCardAndExecuteIfReady(new Maneuver());
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 2));

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void when_playing_ram_and_choosing_a_valid_target_the_choice_of_card_and_targets_is_removed()
	{
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		Coordinate position = new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1);
		matchController.placeEntity(position, new Ship(46));
		matchController.chooseCardAndExecuteIfReady(new Ram());
		matchController.chooseTargetAndExecuteMoveIfReady(position);

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void when_playing_steer_and_choosing_a_valid_target_the_choice_of_card_and_targets_is_removed()
	{
		matchController.chooseCardAndExecuteIfReady(new Steer());
		matchController.chooseTargetAndExecuteMoveIfReady(matchController.possibleTargets().getFirst());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}


	@Test
	void choosing_the_same_coordinate_for_laying_mines_twice_should_remove_it_as_a_target()
	{
		matchController.chooseCardAndExecuteIfReady(new LayMines());
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(2, currentPlayerPosition.progress() + 4));
		// Remove the first target
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(2, currentPlayerPosition.progress() + 4));

		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(1, currentPlayerPosition.progress() + 4));

        var targets = matchController.targets();
        assertEquals(1, targets.length);
		assertEquals(new Coordinate(1, currentPlayerPosition.progress() + 4), matchController.targets()[0]);
	}

	@Test
	void if_computer_player_is_starting_player_controller_automatically_handles_its_moves_and_ends_turn_afterwards()
	{
		ComputerPlayer cpu = new ClosedBot(42, new MaximizeGain());
		List<ComputerPlayer> players = new ArrayList<>();
		players.add(cpu);
		matchController = new MatchController(
                new Setup()
					.withHumanPlayers(1)
					.withComputerPlayers(players)
					.withStartingPlayer(cpu)
					.build()
        );
		int currentPlayer = matchController.currentTurn();
		matchController.startMatch();
		while(!matchController.playerIsBeingChecked())
		{
			Thread.onSpinWait();
		}
		while (matchController.playerIsBeingChecked() || matchController.computerPlayerIsProcessing())
		{
			Thread.onSpinWait();
		}
		int currentPlayer2 = matchController.currentTurn();
		assertNotEquals(currentPlayer, currentPlayer2);
	}

	@Test
	void when_trying_to_choose_a_target_but_no_card_then_no_move_is_made_and_the_target_is_not_chosen()
	{
		matchController
			= new MatchController(
                new Setup()
				.withHumanPlayers(2)
				.withRockSpawner(new InactiveRockSpawner())
				.build()
        );

		Coordinate position = matchController.currentPlayerPosition();
		Coordinate target = position.plus(Direction.FORWARD);
		matchController.chooseTargetAndExecuteMoveIfReady(target);
		Coordinate positionAfter = matchController.currentPlayerPosition();

		assertEquals(position, positionAfter);
		assertEquals(0, matchController.targets().length);
	}
}
