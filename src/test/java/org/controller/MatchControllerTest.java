package org.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Mine;
import org.model.entities.Ship;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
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
	void variables_should_be_null_on_setup()
	{
		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void target_coordinate_amount_should_be_based_on_selected_card()
	{
		matchController.chooseCardAndExecute(new LayMines());
		int targetCount = matchController.requiredFields();
		assertEquals(2, targetCount);
		assertEquals(LayMines.class, matchController.lockedCard().getClass());

		matchController.chooseCardAndExecute(new Steer());
		targetCount = matchController.requiredFields();
		assertEquals(1, targetCount);
		assertEquals(Steer.class, matchController.lockedCard().getClass());

		matchController.chooseCardAndExecute(new ForwardOne());
		targetCount = matchController.requiredFields();
		assertEquals(0, targetCount);
		assertNull(matchController.lockedCard());
	}

	@Test
	void playing_broadside_left_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new BroadsideLeft());

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void playing_broadside_right_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new BroadsideRight());

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void playing_forward_one_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new ForwardOne());

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void playing_forward_two_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new ForwardTwo());

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_target_after_playing_hook_should_execute_move_and_restore_gui_params_to_default()
	{
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		Coordinate position = new Coordinate(currentPlayerPosition.lane() + 1, currentPlayerPosition.progress() + 2);
		matchController.getMatch().board().placeEntity(position, new Ship(67));
		matchController.chooseCardAndExecute(new Hook());
		matchController.setTargetAndExecuteMove(position);

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_two_targets_after_playing_lay_mines_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new LayMines());
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		matchController.setTargetAndExecuteMove(new Coordinate(1, currentPlayerPosition.progress() + 4));
		matchController.setTargetAndExecuteMove(new Coordinate(2, currentPlayerPosition.progress() + 4));

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_target_that_is_a_ship_after_playing_maneuver_should_execute_move_and_restore_gui_params_to_default()
	{
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		matchController.getMatch().board().placeEntity(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1), new Ship(98));
		matchController.chooseCardAndExecute(new Maneuver());
		matchController.setTargetAndExecuteMove(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 2));

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_target_that_is_a_mine_after_playing_maneuver_should_execute_move_and_restore_gui_params_to_default()
	{
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		matchController.getMatch().board().placeEntity(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1), new Mine(-1));
		matchController.chooseCardAndExecute(new Maneuver());
		matchController.setTargetAndExecuteMove(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 2));

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_target_after_playing_ram_should_execute_move_and_restore_gui_params_to_default()
	{
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		Coordinate position = new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1);
		matchController.getMatch().board().placeEntity(position, new Ship(46));
		matchController.chooseCardAndExecute(new Ram());
		matchController.setTargetAndExecuteMove(position);

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}

	@Test
	void choosing_target_after_playing_steer_should_execute_move_and_restore_gui_params_to_default()
	{
		matchController.chooseCardAndExecute(new Steer());
		matchController.setTargetAndExecuteMove(matchController.possibleTargets().getFirst());

		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
		assertEquals(0, matchController.targetIndex());
	}


	@Test
	void choosing_the_same_Coordinate_for_laying_mines_twice_should_remove_it_from_targets()
	{
		matchController.chooseCardAndExecute(new LayMines());
		Coordinate currentPlayerPosition = matchController.getMatch().currentPlayerPosition();
		matchController.setTargetAndExecuteMove(new Coordinate(2, currentPlayerPosition.progress() + 4));
		// Remove the first target
		matchController.setTargetAndExecuteMove(new Coordinate(2, currentPlayerPosition.progress() + 4));

		matchController.setTargetAndExecuteMove(new Coordinate(1, currentPlayerPosition.progress() + 4));

		assertEquals(new Coordinate(1, currentPlayerPosition.progress() + 4), matchController.targets()[0]);
		assertNull(matchController.targets()[1]);
	}

	@Test
	void choosing_card_that_is_not_currently_playable_should_set_requiredFields_to_minus_one()
	{
		matchController.chooseCardAndExecute(new Hook());
		assertEquals(-1, matchController.requiredFields());
	}

	@Test
	void ending_all_turns_should_start_a_new_round()
	{
		for(int i = 0; i < matchController.getMatch().activePlayers().size(); i++)
		{
			matchController.endTurn();
		}
		assertEquals(2, matchController.rounds());
	}

	@Test
	void setting_hover_targets_should_set_hover_targets()
	{
		Card c = new ForwardOne();
		matchController.setHoverTargets(c);
		List<Coordinate> hoverTargets = matchController.hoverTargets();
		List<Coordinate> possibleTargets = c.possibleTargets(matchController.getMatch().board(),
				matchController.getMatch().currentPlayerPosition(),
				matchController.currentPlayer().getPlayerID());

		assertEquals(hoverTargets.size(), possibleTargets.size());
		assertEquals(hoverTargets.getFirst(), possibleTargets.getFirst());
	}

	@Test
	void hovering_over_nothing_should_remove_hover_targets()
	{
		Card c = new LayMines();
		matchController.chooseCardAndExecute(c);
		matchController.setHoverTargets(null);
		assertEquals(0, matchController.hoverTargets().size());
	}

	@Test
	void hovering_over_different_card_than_locked_should_reset_gui_parameters()
	{
		Card c = new LayMines();
		matchController.chooseCardAndExecute(c);
		matchController.setHoverTargets(new ForwardOne());
		assertEquals(0, matchController.requiredFields());
		assertEquals(0, matchController.targetIndex());
		assertEquals(0 , matchController.possibleTargets().size());
		assertNull(matchController.lockedCard());
		assertNull(matchController.targets());
	}

	@Test
	void if_computer_player_is_starting_player_controller_automatically_handles_its_moves_and_ends_turn_afterwards()
	{
		ComputerPlayer p = new ClosedBot(42, new MaximizeGain());
		List<ComputerPlayer> players = new ArrayList<>();
		players.add(p);
		matchController = new MatchController(
                new Setup()
				.withHumanPlayers(3)
				.withComputerPlayers(players)
				.withStartingPlayer(p)
				.build()
        );
		int currentPlayer = matchController.getMatch().currentPlayer();
		matchController.checkAndHandleNextPlayer();
		while (matchController.computerPlayerIsProcessing())
		{
		}
		int currentplayer2 = matchController.getMatch().currentPlayer();
		assertNotEquals(currentPlayer, currentplayer2);
	}

	@Test
	void if_player_wins_next_player_is_picked()
	{
		matchController = new MatchController(
                new Setup()
				.withHumanPlayers(3)
				.withRockSpawner(new InactiveRockSpawner())
				.build()
        );
		int currentPlayerBefore = matchController.getMatch().currentPlayer();
		ForwardMove move = new ForwardMove(Setup.minimumBoardProgress-2);
		matchController.getMatch().executeMove(move);
		matchController.chooseCardAndExecute(new ForwardTwo());
		int currentPlayerAfter = matchController.getMatch().currentPlayer();
		assertNotEquals(currentPlayerBefore, currentPlayerAfter);
	}

	@Test
	void if_player_wins_last_game_is_over()
	{
		matchController = new MatchController(
                new Setup()
				.withHumanPlayers(2)
				.withRockSpawner(new InactiveRockSpawner())
				.build()
        );
		ForwardMove move = new ForwardMove(Setup.minimumBoardProgress-2);
		matchController.getMatch().executeMove(move);
		matchController.chooseCardAndExecute(new ForwardTwo());
		assertTrue(matchController.isGameOver());
	}

	@Test
	void if_target_is_being_set_but_no_card_chosen_nothing_happens()
	{
		matchController = new MatchController(
                new Setup()
				.withHumanPlayers(2)
				.withRockSpawner(new InactiveRockSpawner())
				.build()
        );
		ForwardMove move = new ForwardMove(Setup.minimumBoardProgress-2);
		matchController.getMatch().executeMove(move);
		Coordinate position = matchController.getMatch().currentPlayerPosition();
		Coordinate target = new Coordinate(position.lane(), position.progress()+1);
		matchController.setTargetAndExecuteMove(target);
		Coordinate positionAfter = matchController.getMatch().currentPlayerPosition();
		//matchController.chooseCard(new ForwardTwo());
		assertEquals(position, positionAfter);
	}

	@Test
	void if_target_is_being_set_that_is_not_in_possibles_nothings_happens()
	{
		matchController = new MatchController(
                new Setup()
				.withHumanPlayers(2)
				.withRockSpawner(new InactiveRockSpawner())
				.build()
        );
		ForwardMove move = new ForwardMove(Setup.minimumBoardProgress-2);
		matchController.getMatch().executeMove(move);
		Coordinate position = matchController.getMatch().currentPlayerPosition();
		Coordinate target = new Coordinate(position.lane(), position.progress()+1);
		Coordinate positionAfter = matchController.getMatch().currentPlayerPosition();
		matchController.chooseCardAndExecute(new Steer());
		matchController.setTargetAndExecuteMove(target);
		assertEquals(position, positionAfter);
	}

}
