package org.model.board.stats;

import org.controller.MatchController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.SimulationSzenario;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.MatchSimulation;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.Waiting;
import org.saveload.AutoSave;
import org.saveload.DummyPersistence;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class BoardStatisticsTest
{

	/**
	 all cards:
	 new ForwardOne(), new ForwardOne(), new ForwardTwo(), new Steer(), new Steer(),
	 new Steer(), new LayMines(), new Hook(), new Ram(), new Maneuver(),
	 new BroadsideRight(), new BroadsideLeft()
	 */
	MatchSimulation szenario;

	BoardStatistics stats;

	/// initialize = every playerdId is present and every entry got empty list


	@Test
	void statistics_initializes_map_with_every_player_id()
	{
		szenario = new SimulationSzenario(4, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		assertNotNull(stats.playerStats);
		assertEquals(stats.playerStats.size(), 4);
		Set<Integer> statKeys = stats.playerStats.keySet();
		List<Integer> playerIds = szenario.getSimulation().activePlayerIDs();

		for(int i : playerIds)
		{
			assertTrue(statKeys.contains(i));
		}
	}

	@Test
	void statistics_initializes_map_with_empty_turn_statistics_object()
	{
		szenario = new SimulationSzenario(4, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();


		List<Integer> playerIds = szenario.getSimulation().activePlayerIDs();

		assertEquals(TurnStatistics.class, stats.playerStats.get(playerIds.getFirst()).getFirst().getClass());
		assertEquals(TurnStatistics.class, stats.playerStats.get(playerIds.get(1)).getFirst().getClass());
		assertEquals(TurnStatistics.class, stats.playerStats.get(playerIds.get(2)).getFirst().getClass());
		assertEquals(TurnStatistics.class, stats.playerStats.get(playerIds.get(3)).getFirst().getClass());
	}

	/// pushNew

	@Test
	void after_ending_turn_new_turn_statistic_is_added_to_players_statistic_list()
	{
		szenario = new SimulationSzenario(4, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int firstPlayerId = szenario.getCurrentPlayer();

		szenario.getSimulation().endTurn();

		assertEquals(2,stats.playerStats.get(firstPlayerId).size());
	}

	/// reset

	@Test
	void if_player_resets_turn_turn_statistic_is_replaced_with_empty_container()
	{
		szenario = new SimulationSzenario(4, new ForwardOne())
			.build();

		MatchController controller = new MatchController(szenario.getSimulation(), new DummyPersistence());
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));

		int playerID = szenario.getCurrentPlayer();

		int recordedMovementBeforeReset = controller.boardStatistics().currentStatOf(playerID).forwardMovements();
		controller.resetTurn();

		int recordedMovementAfterReset = controller.boardStatistics().currentStatOf(playerID).forwardMovements();

		assertNotEquals(recordedMovementBeforeReset, recordedMovementAfterReset);
		assertEquals(0, recordedMovementAfterReset);
	}

	/// movesPlayed

	@Test
	void if_hook_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new Hook())
			.withShipCloseBy(0,1)
			.withShipCloseBy(1,2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+2);
		szenario.executeMove(new Hook(), new HookMove(target));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), HookMove.class.getSimpleName()));
	}

	@Test
	void if_maneuver_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2,
			new Maneuver())
			.withShipCloseBy(0,1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), ManeuverMove.class.getSimpleName()));
	}

	@Test
	void if_ram_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new Ram(), new ForwardOne())
			.forwardCurrentPlayer(1)
			.withShipCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), RamMove.class.getSimpleName()));
	}

	@Test
	void if_steer_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new Steer())
			.build();
		stats = szenario.getSimulation().boardStatistics();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), SteerMove.class.getSimpleName()));
	}

	@Test
	void if_layMines_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new LayMines())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), LayMinesMove.class.getSimpleName()));
	}

	@Test
	void if_broadside_right_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new BroadsideRight())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), BroadsideMove.class.getSimpleName()));
	}

	@Test
	void if_broadside_left_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new BroadsideLeft())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), BroadsideMove.class.getSimpleName()));
	}

	@Test
	void if_forward_one_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), ForwardMove.class.getSimpleName()));
	}

	@Test
	void if_forward_two_move_is_being_played_number_increments()
	{
		szenario = new SimulationSzenario(2, new ForwardTwo())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardTwo(), new ForwardMove(2));
		assertEquals(1, findCountOfMove(szenario.getCurrentPlayer(), ForwardMove.class.getSimpleName()));
	}

	/// expectedNumberOfMovesPlayed

	@Test
	void after_bot_moves_are_calculated_the_expected_amount_of_moves_are_being_set_in_expectedNumberOfMovesPlayed()
	{
		ComputerPlayer player = new ClosedBot(new MaximizeGain());
		Match match = new Setup()
			.withStartingCards(List.of(new ForwardOne(), new ForwardTwo()))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(1)
			.withComputerPlayers(List.of(player))
			.withStartingPlayer(player)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		stats = controller.boardStatistics();
		int startingID = player.getPlayerID();
		controller.startMatch();

		while(controller.currentPlayerIsComputer())
		{
			controller.refreshBots();
		}
		assertEquals(
			2,
			stats.playerStats.get(startingID).getFirst().expectedNumberOfMovesPlayed());
	}

	/// moveSequence

	@Test
	void if_move_is_played_it_is_added_to_list_of_moveSequence_in_correct_order()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo())
			.forwardCurrentPlayer(1)
			.build();

		int playerID = szenario.getCurrentPlayer();

		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardTwo(), new ForwardMove(2));

		List<String> expectedList = List.of(ForwardOne.class.getSimpleName(), ForwardTwo.class.getSimpleName());

		assertEquals(expectedList, stats.currentStatOf(playerID).moveSequence());

	}

	/// handSize

	@Test
	void hand_size_is_being_set_on_default_at_start()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo())
			.build();

		int startingID = szenario.getCurrentPlayer();
		stats = szenario.getSimulation().boardStatistics();

		assertEquals(Setup.STARTING_HAND_SIZE, stats.currentStatOf(startingID).handSize());
	}

	@Test
	void after_drawing_cards_handSize_is_being_set()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo(),
			new ForwardOne(), new ForwardTwo(), new ForwardOne())
			.build();

		int startingID = szenario.getCurrentPlayer();
		stats = szenario.getSimulation().boardStatistics();
		szenario.skipRound(startingID);

		assertEquals(Setup.STARTING_HAND_SIZE + Setup.DEFAULT_DRAW_AMOUNT,
			stats.currentStatOf(startingID).handSize());
	}

	/// positions

	@Test
	void after_moving_to_different_coordinate_position_is_added_to_positions_list()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();

		stats.currentStatOf(playerID).positions().getFirst();

		assertEquals(szenario.getCurrentPlayerPosition(), stats.currentStatOf(playerID).positions().getFirst());

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));

		assertEquals(szenario.getCurrentPlayerPosition(), stats.currentStatOf(playerID).positions().get(1));
	}

	@Test
	void playing_lay_mines_card_does_not_lead_to_position_adding_in_list()
	{
		szenario = new SimulationSzenario(2, new LayMines())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new LayMines(), createLayMinesMove());

		// only start position
		assertEquals(1, stats.currentStatOf(playerID).positions().size());

	}

	@Test
	void every_movement_is_being_added_to_positions_list()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo())
			.forwardCurrentPlayer(4)
			.withRockCloseBy(0, 2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();

		szenario.skipRound(playerID);
		szenario.executeMove(new ForwardTwo(), new ForwardMove(2));
		assertEquals(4, stats.currentStatOf(playerID).positions().size());

	}

	/// expectedPositionAfterTurn

	@Test
	void estimated_bot_position_after_turn_is_being_added_right_after_calculation_of_moves()
	{
		ComputerPlayer player = new ClosedBot(new MaximizeGain());
		Match match = new Setup()
			.withStartingCards(List.of(new ForwardOne()))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(1)
			.withComputerPlayers(List.of(player))
			.withStartingPlayer(player)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		stats = controller.boardStatistics();
		int playerID = controller.currentTurnID();
		controller.startMatch();

		while(controller.currentPlayerIsComputer())
		{
			controller.refreshBots();
		}

		assertNotNull(stats.playerStats.get(playerID).getFirst().expectedPositionAfterTurn());
	}

	/// riskLevel

	@Test
	void low_risk_end_position_results_in_recording_risk_level_1()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(1)
			.withShipCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();
		int riskLevel = stats.playerStats.get(playerID).getFirst().riskLevel();

		assertEquals(1, riskLevel);
	}

	@Test
	void second_low_risk_end_position_results_in_recording_risk_level_2()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(1)
			.withRockCloseBy(0,1)
			.build();

		MatchController controller = new MatchController(szenario.getSimulation(), new DummyPersistence());
		int playerID = controller.currentTurnID();
		controller.endTurn();

		int riskLevel = controller.boardStatistics().playerStats.get(playerID).getFirst().riskLevel();

		assertEquals(2, riskLevel);
	}

	@Test
	void  medium_low_risk_end_position_results_in_recording_risk_level_3()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(1)
			.withRockCloseBy(0,1)
			.withRockCloseBy(0,-1)
			.build();

		MatchController controller = new MatchController(szenario.getSimulation(), new DummyPersistence());
		int playerID = controller.currentTurnID();
		controller.endTurn();

		int riskLevel = controller.boardStatistics().playerStats.get(playerID).getFirst().riskLevel();

		assertEquals(3, riskLevel);
	}

	@Test
	void second_highest_risk_end_position_results_in_recording_risk_level_4()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(3)
			.withMineCloseBy(0,1)
			.withRockCloseBy(0,-1)
			.build();

		MatchController controller = new MatchController(szenario.getSimulation(), new DummyPersistence());
		int playerID = controller.currentTurnID();
		controller.endTurn();

		int riskLevel = controller.boardStatistics().playerStats.get(playerID).getFirst().riskLevel();

		assertEquals(4, riskLevel);
	}

	@Test
	void highest_risk_end_position_results_in_recording_risk_level_5()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(3)
			.withMineCloseBy(0,1)
			.withMineCloseBy(0,-2)
			.build();

		MatchController controller = new MatchController(szenario.getSimulation(), new DummyPersistence());
		int playerID = controller.currentTurnID();
		controller.endTurn();

		int riskLevel = controller.boardStatistics().playerStats.get(playerID).getFirst().riskLevel();

		assertEquals(5, riskLevel);
	}

	/// pathWalked

	@Test
	void moving_in_any_direction_increments_pathWalked()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft(), new BroadsideRight(), new ForwardOne())
			.draw(4)
			.forwardCurrentPlayer(1)
			.withRockCloseBy(0,1)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));

		// 1 nach vorne (setup), 1 nach vorne (Forward) 2 nach hinten (Rock), 1 links, 1 rechts
		assertEquals(6, stats.currentStatOf(playerID).pathWalked());
	}

	@Test
	void moving_straight_to_finish_line_with_one_collision_sets_path_walked_to_board_size_plus_three()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
			.draw(2)
			.forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -3)
			.withRockCloseBy(0,1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		szenario.executeMove(new ForwardOne(), new ForwardMove(6));
		// walking to finish + 2 setback + 1 cause moved on obstacle position
		assertEquals(Setup.MINIMUM_BOARD_PROGRESS +3, stats.currentStatOf(playerID).pathWalked());
	}

	/// ## ForwardMovements
	/// * -> Forward: Forward, Steer, Hook, Ram, Maneuver
	/// * Backward: Ram, Hook, Broadside, Maneuver; Rock, Mine
	/// * Sideways: Ram, Maneuver, Steer, BroadSide

	@Test
	void moving_forward_increments_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Hook(), new Ram(), new Maneuver())
			.draw(10)
			.withShipCloseBy(0,3)
			.withShipCloseBy(1,3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		assertEquals(2, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(4, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(5, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(6, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(7, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());
	}

	@Test
	void moving_backward_by_card_interaction_does_not_increment_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
			.draw(10)
			.forwardCurrentPlayer(5)
			.withShipCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(5, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(5, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());
	}

	@Test
	void moving_backward_by_being_hooked_does_not_increment_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int startingPlayerID = szenario.getCurrentPlayer();

		szenario.getSimulation().endTurn();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		szenario.getSimulation().endTurn();
		assertEquals(0, stats.currentStatOf(startingPlayerID).forwardMovements());
	}

	@Test
	void moving_backward_by_being_broadsided_does_not_increment_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		szenario.getSimulation().endTurn();
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());
	}

	@Test
	void moving_backward_by_entity_interactions_does_not_increment_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(2)
			.withMineCloseBy(0,1)
			.withRockCloseBy(0,2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(3, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		assertEquals(6, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());
	}

	@Test
	void moving_sideways_does_not_increment_forwardMovements()
	{
		szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
			.draw(10)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.LEFT));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).forwardMovements());
	}

	/// ## BackwardsMovements
	/// * Forward: Forward, Steer, Hook, Ram, Maneuver
	/// * -> Backward: Ram, Hook, Broadside, Maneuver, LayMines; Rock, Mine
	/// * Sideways: Ram, Maneuver, Steer, BroadSide

	@Test
	void moving_forward_does_not_increment_backwardsMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Hook(), new Ram(), new Maneuver())
			.draw(10)
			.withShipCloseBy(0,3)
			.withShipCloseBy(1,3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	@Test
	void moving_backward_by_card_interaction_does_increment_backwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
			.draw(10)
			.forwardCurrentPlayer(5)
			.withShipCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(2, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(3, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	@Test
	void moving_backward_by_being_hooked_does_increment_backwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	@Test
	void moving_backward_by_being_broadsided_does_increment_backwardMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		szenario.getSimulation().endTurn();
		assertEquals(2, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	@Test
	void moving_backward_by_entity_interactions_does_increment_backwardsMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(2)
			.withMineCloseBy(0,1)
			.withRockCloseBy(0,2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(2, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		assertEquals(4, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	@Test
	void moving_sideways_does_not_increment_backwardsMovements()
	{
		szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
			.draw(10)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.LEFT));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).backwardsMovements());
	}

	/// ## SidewaysMovements
	/// * Forward: Forward, Steer, Hook, Ram, Maneuver
	/// * Backward: Ram, Hook, Broadside, Maneuver, LayMines; Rock, Mine
	/// * -> Sideways: Ram, Maneuver, Steer, BroadSide

	@Test
	void moving_forward_does_not_increment_SidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Steer(), new Hook(), new Ram(), new Maneuver())
			.draw(10)
			.withShipCloseBy(0,3)
			.withShipCloseBy(1,3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	@Test
	void moving_backward_by_card_interaction_does_not_increment_sidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
			.draw(10)
			.forwardCurrentPlayer(5)
			.withShipCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	@Test
	void moving_backward_by_being_hooked_does_not_increment_sidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
		szenario.executeMove(new Hook(), new HookMove(target));
		szenario.getSimulation().endTurn();
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	@Test
	void moving_backward_by_being_broadsided_does_not_increment_sidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		szenario.getSimulation().endTurn();
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	@Test
	void moving_backward_by_entity_interactions_does_increment_sidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(2)
			.withMineCloseBy(0,1)
			.withRockCloseBy(0,2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		assertEquals(0, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	@Test
	void moving_sideways_increments_SidewaysMovements()
	{
		szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
			.draw(10)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
		szenario.executeMove(new Maneuver(), new ManeuverMove(target));
		assertEquals(2, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(3, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		playerPosition = szenario.getCurrentPlayerPosition();
		target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(4, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		assertEquals(5, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());

		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		assertEquals(6, stats.currentStatOf(szenario.getCurrentPlayer()).sidewaysMovements());
	}

	/// hitsOnShips

	@Test
	void broadside_on_ship_increments_hitsOnShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).hitsOnShips());
	}

	@Test
	void ram_on_ship_increments_hitsOnShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Ram())
			.forwardCurrentPlayer(1)
			.withShipCloseBy(1,0)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).hitsOnShips());
	}

	@Test
	void hook_on_ship_increments_hitsOnShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
			.withShipCloseBy(1,2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+2);
		szenario.executeMove(new Hook(), new HookMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).hitsOnShips());
	}

	/// activeMineOnShip

	@Test
	void if_lay_mine_target_is_ship_activeMineOnShip_increments()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(4));
		Coordinate target = szenario.getCurrentPlayerPosition();
		szenario.getSimulation().endTurn();

		int playerID = szenario.getCurrentPlayer();

		Coordinate[] coords = {target, new Coordinate(target.lane()+1, target.progress())};
		szenario.executeMove(new LayMines(), new LayMinesMove(coords));

		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).activeMineOnShip());

	}

	/// activeMineOnRock

	@Test
	void if_lay_mine_target_is_rock_activeMineOnRock_increments()
	{

	}

	/// activeMineOnMine

	@Test
	void if_lay_mine_target_is_mine_activeMineOnMine_increments()
	{

	}

	/// placeAtEndOfTurn und placeAtEndOfTurnInActives

	// 1. endofTurn    2 -> 1
	// 2. inActives    2 (4) -> 1 (3)

	@Test
	void if_player_leads_his_place_in_actives_is_1()
	{

	}

	@Test
	void if_player_leads_and_no_players_has_won_yet_place_overall_is_1()
	{

	}

	@Test
	void if_one_player_has_already_won_and_player_is_leading_his_place_overall_is_2()
	{

	}


	/// score

	@Test
	void after_calculating_score_of_bot_move_sequence_it_is_recorded()
	{

	}

	/// processingTime

	@Test
	void after_calculating_move_sequence_think_processing_time_of_bot_is_recorded()
	{

	}


	/// targetedByShips

	@Test
	void being_target_of_broadside_increments_targetedByShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).targetedByShips());
	}

	@Test
	void being_target_of_ram_increments_targetedByShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Ram())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress());
		szenario.executeMove(new Ram(), new RamMove(target));
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).targetedByShips());
	}

	@Test
	void being_target_of_hook_increments_targetedByShips()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
			.forwardCurrentPlayer(2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.getSimulation().endTurn();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+2);
		szenario.executeMove(new Hook(), new HookMove(target));
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).targetedByShips());
	}

	/// damageMines
/*
	@Test
	void hitting_ship_with_mine_increments_damageMines()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.withShipCloseBy(0,4)
			.build();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getDamageMines());
	}

	/// mineCollisions

	@Test
	void getting_directly_hit_by_mine_increments_mineCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.build();
		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardOne(), new ForwardMove(4));
		szenario.getSimulation().endTurn();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getMineCollisions());
	}

	@Test
	void getting_hit_by_mine_via_mine_drift_increments_mineCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.withMineCloseBy(0,1)
			.build();
		szenario.getSimulation().endTurn();
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getMineCollisions());
	}

	@Test
	void getting_hit_by_mine_via_chain_reaction_increments_mineCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(),new Steer())
			.withMineCloseBy(1,1)
			.withRockCloseBy(1,2)
			.forwardCurrentPlayer(1)
			.build();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getMineCollisions());
	}

	@Test
	void pathing_into_mine_increments_mineCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.withMineCloseBy(0,1)
			.build();
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getMineCollisions());
	}

	/// rockCollisions

	@Test
	void pathing_into_rock_increments_rockCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.withRockCloseBy(0,1)
			.build();
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getRockCollisions());
	}

	@Test
	void getting_hit_by_rock_via_chain_reaction_increments_rockCollisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(),new Steer())
			.withRockCloseBy(1,1)
			.withMineCloseBy(1,2)
			.forwardCurrentPlayer(1)
			.build();
		Coordinate playerPosition = szenario.getCurrentPlayerPosition();
		Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
		szenario.executeMove(new Steer(), new SteerMove(target));
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getRockCollisions());
	}*/

	/// inactiveTurns

	@Test
	void if_computer_player_does_not_play_a_move_in_turn_inactiveTurns_is_incremented()
	{
		ComputerPlayer inactive = new ClosedBot(new Waiting());
		Match match = new Setup()
			.withHumanPlayers(1)
			.withComputerPlayers(List.of(inactive))
			.withStartingPlayer(inactive)
			.build();
		stats = match.boardStatistics();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		int inactiveTurnID = controller.currentTurnID();
		controller.startMatch();


		while(controller.currentPlayerIsComputer())
		{
			controller.refreshBots();
		}
		assertEquals(
			1,
			stats.playerStats.get(inactiveTurnID).getFirst().inactiveTurn());
	}

	@Test
	void if_human_player_does_not_play_a_move_in_turn_inactiveTurns_is_incremented()
	{
		Match match = new Setup()
			.withHumanPlayers(2)
			.build();
		stats = match.boardStatistics();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		int inactiveTurnID = controller.currentTurnID();
		controller.endTurn();

		assertEquals(
			1,
			stats.playerStats.get(inactiveTurnID).getFirst().inactiveTurn());
	}

	/// leadingTurns

	@Test
	void times_player_lead_is_incremented_correctly_when_a_player_ends_the_turn_while_being_first_place()
	{


	}

	@Test
	void if_player_is_not_first_place_turn_is_not_counted_as_leading_turn()
	{

	}

	/// place

	@Test
	void finishing_sets_players_place()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		assertEquals(1, stats.currentStatOf(playerID).place());
	}

	@Test
	void place_of_player_that_does_not_reach_finish_line_is_last()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2) // One before finish line
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1)); // Reach finish line
		assertEquals(2, stats.currentStatOf(2).place());
	}

	/// clearMines
	/*
	@Test
	void destruction_of_mine_by_mine_increments_clearMines()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.withMineCloseBy(0,4)
			.build();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1,  stats.currentStatOf(szenario.getCurrentPlayer()).getClearMines());
	}

	@Test
	void destruction_of_rock_by_mine_increments_clearMines()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.withRockCloseBy(0,4)
			.build();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getClearMines());
	}

	/// destroyedMines

	@Test
	void destruction_of_mine_by_mine_increments_destroyedMines()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.withMineCloseBy(0,4)
			.build();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getDestroyedMines());
	}

	/// destroyedRocks

	@Test
	void destruction_of_rock_by_mine_increments_destroyedRocks()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
			.withRockCloseBy(0,4)
			.build();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).getDestroyedRocks());
	}*/




	private int findCountOfMove(int playerID, String className)
	{
		return stats.currentStatOf(playerID).movesPlayed.get(className);
	}

	private LayMinesMove createLayMinesMove()
	{
		Coordinate target1 = new Coordinate(szenario.getCurrentPlayerPosition().lane(),
			szenario.getCurrentPlayerPosition().progress() + 4);
		Coordinate target2 = new Coordinate(szenario.getCurrentPlayerPosition().lane() + 1,
			szenario.getCurrentPlayerPosition().progress() + 4);
		return new LayMinesMove(new Coordinate[]{target1, target2});
	}

}
