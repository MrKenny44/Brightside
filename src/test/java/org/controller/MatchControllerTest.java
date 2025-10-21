package org.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.GameBoard;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Mine;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.HumanPlayer;
import org.model.player.Player;
import org.model.player.strategy.MaximizeGain;
import org.online.LocalMatch;
import org.saveload.DummyPersistence;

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
				new LocalMatch(new Setup().withRockSpawner(new InactiveRockSpawner()).build()),
                new DummyPersistence(),
                0
        );
	}

	@AfterEach
	void tearDown()
	{
		matchController = null;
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
		Coordinate position = new Coordinate(currentPlayerPosition.lane() + 1,
			currentPlayerPosition.progress() + 2);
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
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(1,
			currentPlayerPosition.progress() + 4));
		matchController.chooseTargetAndExecuteMoveIfReady(new Coordinate(2,
			currentPlayerPosition.progress() + 4));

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
		matchController.chooseTargetAndExecuteMoveIfReady(
			new Coordinate(currentPlayerPosition.lane(),
				currentPlayerPosition.progress() + 2));

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void when_playing_ram_and_choosing_a_valid_target_the_choice_of_card_and_targets_is_removed()
	{
		Coordinate currentPlayerPosition = matchController.currentPlayerPosition();
		Coordinate position = new Coordinate(currentPlayerPosition.lane(),
			currentPlayerPosition.progress() + 1);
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
		matchController.chooseTargetAndExecuteMoveIfReady(matchController
			.possibleTargets()
			.orElseThrow()
			.getFirst());

		assertTrue(matchController.chosenCard().isEmpty());
		assertEquals(0, matchController.targets().length);
	}

	@Test
	void if_computer_player_is_starting_player_controller_automatically_handles_its_moves_and_ends_turn_afterwards()
	{
		ComputerPlayer cpu = new ClosedBot(42, new MaximizeGain());
		List<ComputerPlayer> players = new ArrayList<>();
		players.add(cpu);
		matchController = new MatchController(
			new LocalMatch(
                new Setup()
					.withHumanPlayers(1)
					.withComputerPlayers(players)
					.withStartingPlayer(cpu)
					.build()
			),
				new DummyPersistence(),
				0
        );
		int playerBefore = matchController.currentTurn();
		matchController.startMatch();
		while(matchController.currentPlayerIsComputer())
		{
			matchController.refreshBots();
		}
		int playerAfter = matchController.currentTurn();
		assertNotEquals(playerBefore, playerAfter);
	}

	@Test
	void when_choosing_a_card_the_possible_moves_correspond_to_the_moves_that_card_enables()
	{
		var steerCard = new Steer();
		var startingLoadout = new ArrayList<>(List.of((Card)steerCard));
		var shipPosition = new Coordinate(2,3);
		var expectedTargetPositions
			= List.of(
				shipPosition.plus(Direction.FORWARD_RIGHT),
				shipPosition.plus(Direction.FORWARD_LEFT));
		var player = new HumanPlayer(0);
		var players = new ArrayList<>(List.of((Player)player));
		var board = new GameBoard(5, 10, new InactiveRockSpawner())
			.placeEntity(shipPosition, new Ship(0));
		var matchProxy = new LocalMatch(new Match(startingLoadout, players, board, player));
		var controller = new MatchController(matchProxy, new DummyPersistence(), 0);

		controller.chooseCardAndExecuteIfReady(steerCard);

		assertEquals(expectedTargetPositions, controller.possibleTargets().orElseThrow());
	}

	@Test
	void when_hovering_a_card_the_possible_moves_correspond_to_the_move_that_card_enables_instead_of_the_chosen_card()
	{
		var steerCard = new Steer();
		var startingLoadout = new ArrayList<>(List.of((Card)steerCard));
		var shipPosition = new Coordinate(2,3);
		var steerTargetPositions
			= List.of(
				shipPosition.plus(Direction.FORWARD_RIGHT),
				shipPosition.plus(Direction.FORWARD_LEFT));
		var player = new HumanPlayer(0);
		var players = new ArrayList<>(List.of((Player)player));
		var board = new GameBoard(5, 10, new InactiveRockSpawner())
			.placeEntity(shipPosition, new Ship(0))
			.placeEntity(shipPosition.plus(Direction.FORWARD), new Mine(0));
		var matchProxy = new LocalMatch(new Match(startingLoadout, players, board, player));
		var controller = new MatchController(matchProxy, new DummyPersistence(), 0);

		controller.hoverCard(steerCard);
		assertEquals(steerTargetPositions, controller.hoveredPossibleTargets().orElseThrow());

		controller.stopHoveringCard();
		assertTrue(controller.hoveredPossibleTargets().isEmpty());
	}
}
