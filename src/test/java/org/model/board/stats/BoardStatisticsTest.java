package org.model.board.stats;

import org.controller.MatchController;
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
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.Waiting;
import org.model.player.strategy.move_search.move_tree.MoveTreeBuilder;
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
	void after_resetting_turn_owning_players_statistic_is_back_to_start_of_turn()
	{
		Card c = new ForwardOne();
		Match match = new Setup()
			.withStartingCards(List.of(c, new ForwardTwo()))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(2)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		int playerID = controller.currentTurnID();


		controller.chooseCardAndExecuteIfReady(c);

		assertEquals(1, controller.boardStatistics().currentStatOf(playerID).forwardMovements());

		controller.resetTurn();

		assertEquals(0, controller.boardStatistics().currentStatOf(playerID).forwardMovements());
	}

	@Test
	void after_resetting_turn_interacted_players_statistic_is_back_to_start_of_turn()
	{
		Card c = new Ram();
		Match match = new Setup()
			.withStartingCards(List.of(c))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(2)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		int playerIDBefore = controller.currentTurnID();
		Coordinate target = controller.currentPlayerPosition();
		controller.endTurn();

		controller.chooseCardAndExecuteIfReady(c);
		controller.chooseTargetAndExecuteMoveIfReady(target);

		assertEquals(1, controller.boardStatistics().currentStatOf(playerIDBefore).targetedByShips());
		controller.resetTurn();

		assertEquals(0, controller.boardStatistics().currentStatOf(playerIDBefore).targetedByShips());
	}

	@Test
	void previously_asynchronously_added_stats_are_not_reset_on_active_turn_reset()
	{
		Card ram = new Ram();
		Card fwd = new ForwardOne();
		Match match = new Setup()
			.withStartingCards(List.of(ram, fwd))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(2)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		int player1 = controller.currentTurnID();
		Coordinate target = controller.currentPlayerPosition();
		controller.endTurn();
		// player 2 plays ram on player1
		controller.chooseCardAndExecuteIfReady(ram);
		controller.chooseTargetAndExecuteMoveIfReady(target);

		assertEquals(1, controller.boardStatistics().currentStatOf(player1).targetedByShips());
		controller.endTurn();

		// player 1 has turn and moves forward
		controller.chooseCardAndExecuteIfReady(fwd);

		// player 1 resets turn
		controller.resetTurn();

		// targeted value ist still present while forward movement is reset
		assertEquals(1, controller.boardStatistics().currentStatOf(player1).targetedByShips());
		assertEquals(0, controller.boardStatistics().currentStatOf(player1).forwardMovements());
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
		ComputerPlayer player = new ClosedBot(new MaximizeGain(), new MoveTreeBuilder().build());
		Match match = new Setup()
			.withStartingCards(List.of(new ForwardOne(), new ForwardTwo()))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(1)
			.withComputerPlayers(player)
			.withStartingPlayer(player)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		stats = controller.boardStatistics();
		int startingID = player.playerID();
		controller.startMatch();

		while(controller.currentPlayer().isComputer())
		{
			controller.refreshBots();
		}
		assertEquals(
			2,
			stats.playerStats.get(startingID).getFirst().expectedNumberOfMovesPlayed());
	}

	/// cardSequence

	@Test
	void if_card_is_played_it_is_added_to_list_of_cardSequence_in_correct_order()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardTwo())
			.forwardCurrentPlayer(1)
			.build();

		int playerID = szenario.getCurrentPlayer();

		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardTwo(), new ForwardMove(2));

		List<String> expectedList = List.of(ForwardOne.class.getSimpleName(), ForwardTwo.class.getSimpleName());

		assertEquals(expectedList, stats.currentStatOf(playerID).cardSequence());

	}

	/// HitSequence

	// als hit zählt -> broadside, ram, hook, lay mines

	@Test
	void ramming_another_player_appends_its_id_to_hit_sequence()
	{
		szenario = new SimulationSzenario(2, new Ram(), new ForwardTwo())
			.build();
		stats = szenario.getSimulation().boardStatistics();
		Coordinate oppPos = szenario.getCurrentPlayerPosition();
		int oppId = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();
		szenario.executeMove(new Ram(), new RamMove(oppPos));
		int playerID = szenario.getCurrentPlayer();

		assertEquals(oppId, stats.currentStatOf(playerID).hitSequence().getFirst());
	}

	@Test
	void broadsiding_another_player_appends_its_id_to_hit_sequence()
	{
		szenario = new SimulationSzenario(2, new BroadsideRight(), new BroadsideLeft(), new ForwardOne())
			.forwardCurrentPlayer(4)
			.withShipCloseBy(1,0)
			.withShipCloseBy(-1,0)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
		szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));

		assertEquals(2, stats.currentStatOf(playerID).hitSequence().size());
	}

	@Test
	void hooking_another_player_appends_its_id_to_hit_sequence()
	{
		szenario = new SimulationSzenario(2, new Hook())
			.withShipCloseBy(1,3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		Coordinate target = new Coordinate(szenario.getCurrentPlayerPosition().lane()+1,
			szenario.getCurrentPlayerPosition().progress()+3);

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new Hook(), new HookMove(target));

		assertEquals(1, stats.currentStatOf(playerID).hitSequence().size());
	}

	@Test
	void drifting_mine_into_another_player_adds_id_to_hit_sequence()
	{
		szenario = new SimulationSzenario(2, new LayMines())
			.withShipCloseBy(0,3)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.executeMove(new LayMines(), createLayMinesMove());
		szenario.skipRound(playerID);

		assertEquals(1, stats.currentStatOf(playerID).hitSequence().size());
	}

	@Test
	void actively_placed_mine_on_ship_adds_id_to_hit_sequence()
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

		assertEquals(1, stats.currentStatOf(playerID).hitSequence().size());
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
		// start pos + 4 fwd + 2 fwd
		assertEquals(7, stats.currentStatOf(playerID).positions().size());

	}

	/// expectedPositionAfterTurn

	@Test
	void estimated_bot_position_after_turn_is_being_added_right_after_calculation_of_moves()
	{
		ComputerPlayer player = new ClosedBot(new MaximizeGain(), new MoveTreeBuilder().build());
		Match match = new Setup()
			.withStartingCards(List.of(new ForwardOne()))
			.withRockSpawner(new InactiveRockSpawner())
			.withHumanPlayers(1)
			.withComputerPlayers(player)
			.withStartingPlayer(player)
			.build();

		MatchController controller = new MatchController(match, new DummyPersistence(), 0);
		stats = controller.boardStatistics();
		int playerID = controller.currentTurnID();
		controller.startMatch();

		while(controller.currentPlayer().isComputer())
		{
			controller.refreshBots();
		}

		assertNotNull(stats.playerStats.get(playerID).getFirst().expectedEndPosition());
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

	/// placeAtEndOfTurn und placeAtEndOfTurnInActives

	// 1. end of Turn    2 -> 1
	// 2. inActives    2 (4) -> 1 (3)

	@Test
	void if_player_leads_his_place_in_actives_and_overall_is_1()
	{
		szenario = new SimulationSzenario(3, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(1)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();

		assertEquals(1, stats.playerStats.get(playerID).getFirst().placeAtEndOfTurn());
		assertEquals(1, stats.playerStats.get(playerID).getFirst().placeAtEndOfTurnInActives());


	}


	@Test
	void if_one_player_has_already_won_and_player_is_leading_his_place_overall_is_2_while_place_in_actives_is_1()
	{
		szenario = new SimulationSzenario(3, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.getSimulation().endTurn(); // end winners turn actively
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn(); // end turn of player2 for place collection

		assertEquals(2, stats.playerStats.get(playerID).getFirst().placeAtEndOfTurn());
		assertEquals(1, stats.playerStats.get(playerID).getFirst().placeAtEndOfTurnInActives());
	}


	/// score

	@Test
	void after_calculating_score_of_bot_move_sequence_it_is_recorded()
	{
		MatchController controller = createControllerGame(List.of(new ForwardTwo()), true, new MaximizeGain());
		stats = controller.boardStatistics();
		int cPlayerID = controller.currentTurnID();
		controller.startMatch();
		while(controller.currentPlayer().isComputer())
		{
			controller.refreshBots();
		}

		assertTrue(stats.playerStats.get(cPlayerID).getFirst().score() > 0);
	}

	/// processingTime

	@Test
	void after_calculating_move_sequence_think_processing_time_of_bot_is_recorded()
	{
		MatchController controller = createControllerGame(List.of(new ForwardTwo(), new ForwardOne()), true, new MaximizeGain());
		stats = controller.boardStatistics();
		int cPlayerID = controller.currentTurnID();
		controller.startMatch();
		while(controller.currentPlayer().isComputer())
		{
			controller.refreshBots();
		}

		assertTrue(stats.playerStats.get(cPlayerID).getFirst().processingTime() > 0);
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

	/// inactiveTurns

	@Test
	void if_computer_player_does_not_play_a_move_in_turn_inactiveTurns_is_incremented()
	{
		MatchController controller = createControllerGame(List.of(new ForwardOne()),true, new Waiting());
		stats = controller.boardStatistics();
		int inactiveTurnID = controller.currentTurnID();

		controller.startMatch();
		while(controller.currentPlayer().isComputer())
		{
			controller.refreshBots();
		}
		assertEquals(1, stats.playerStats.get(inactiveTurnID).getFirst().inactiveTurn());
	}

	@Test
	void if_human_player_does_not_play_a_move_in_turn_inactiveTurns_is_incremented()
	{
		MatchController controller = createControllerGame(List.of(new ForwardOne()),false, null);
		stats = controller.boardStatistics();
		int inactiveTurnID = controller.currentTurnID();
		controller.endTurn();

		assertEquals(1, stats.playerStats.get(inactiveTurnID).getFirst().inactiveTurn());
	}

	/// leadingTurns

	@Test
	void times_player_lead_is_incremented_correctly_when_a_player_ends_the_turn_while_being_first_place()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new ForwardOne(), new ForwardMove(1));
		szenario.getSimulation().endTurn();
		assertEquals(1, stats.playerStats.get(playerID).getFirst().leadingTurns());
	}

	@Test
	void if_player_is_not_first_place_turn_is_not_counted_as_leading_turn()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(4)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();
		assertEquals(0, stats.playerStats.get(playerID).getFirst().leadingTurns());
	}

	/// LEADING ROUNDS

	@Test
	void if_player_finishes_a_round_nearest_to_finish_leading_rounds_increments()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int player1 = szenario.getCurrentPlayer();
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		szenario.getSimulation().endTurn();

		int player2 = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();

		assertEquals(1, stats.currentStatOf(player1).leadingRounds());
		assertEquals(0, stats.currentStatOf(player2).leadingRounds());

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
		assertEquals(1, stats.currentStatOf(playerID).finalPlace());
	}

	@Test
	void final_place_of_player_that_does_not_reach_finish_line_is_last()
	{
		szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
			.forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2) // One before finish line
			.build();
		stats = szenario.getSimulation().boardStatistics();

		szenario.executeMove(new ForwardOne(), new ForwardMove(1)); // Reach finish line
		assertEquals(2, stats.currentStatOf(2).finalPlace());
	}


	/// ACTIVE_MINES_ON_SHIPS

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

		assertEquals(1, stats.currentStatOf(playerID).activeMineOnShip());
	}

	/// ACTIVE_MINES_ON_ROCKS

	@Test
	void if_lay_mine_target_is_rock_activeMineOnRock_increments()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.withRockCloseBy(0, 4)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.executeMove(new LayMines(), createLayMinesMove());

		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).activeMineOnRock());
	}

	/// ACTIVE_MINES_ON_MINES

	@Test
	void if_lay_mine_target_is_mine_activeMineOnMine_increments()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.withMineCloseBy(0, 4)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.executeMove(new LayMines(), createLayMinesMove());

		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).activeMineOnMine());
	}

	/// ACTIVE_MINE_COLLISIONS

	@Test
	void moving_actively_into_mine_increments_active_mine_collisions()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.withMineCloseBy(0, 4)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.executeMove(new ForwardOne(), new ForwardMove(4));

		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).activeMineCollisions());
	}

	/// ACTIVE_ROCK_COLLISIONS

	@Test
	void moving_actively_into_rock_increments_active_rock_collisions()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.withRockCloseBy(0, 4)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		szenario.executeMove(new ForwardOne(), new ForwardMove(4));

		assertEquals(1, stats.currentStatOf(szenario.getCurrentPlayer()).activeRockCollisions());
	}

	/// PASSIVE_MINE_COLLISIONS

	@Test
	void if_mine_drift_hits_ship_passive_mine_collisions_of_player_increments()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(3)
			.withMineCloseBy(0,1)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.skipRound(playerID);
		assertEquals(1, stats.currentStatOf(playerID).passiveMineCollisions());
	}


	/// PASSIVE_ROCK_COLLISIONS

	@Test
	void if_player_lands_on_rock_after_getting_hit_passive_rock_collisions_of_player_increments()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.forwardCurrentPlayer(3)
			.withMineCloseBy(0,1)
			.withRockCloseBy(0,-1)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.skipRound(playerID);
		assertEquals(1, stats.currentStatOf(playerID).passiveRockCollisions());
	}

	/// PASSIVE_MINE_ON_SHIP

	@Test
	void passively_colliding_with_own_mine_does_not_increment_passive_mines_on_ship()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.executeMove(new LayMines(), createLayMinesMove());
		szenario.executeMove(new ForwardOne(), new ForwardMove(3));
		szenario.skipRound(playerID);

		assertEquals(0, stats.currentStatOf(playerID).passiveMineOnShip());

	}

	@Test
	void drifting_mine_into_ship_results_in_incrementation_of_passive_mines_on_ships()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.forwardCurrentPlayer(3)
			.build();
		stats = szenario.getSimulation().boardStatistics();


		Coordinate target = new Coordinate(szenario.getSimulation().currentPlayerPosition().lane(),
			szenario.getSimulation().currentPlayerPosition().progress()+1);
		Coordinate[] coordinates = {new Coordinate(target.lane()+1, target.progress()), target};

		szenario.getSimulation().endTurn();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new LayMines(), new LayMinesMove(coordinates));
		szenario.getSimulation().endTurn();

		assertEquals(1, stats.currentStatOf(playerID).passiveMineOnShip());
	}

	/// PASSIVE_MINE_ON_ROCK

	@Test
	void mine_drift_that_destroys_rock_increments_passive_mines_on_rocks()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new ForwardOne())
			.withRockCloseBy(0, 3)
			.build();
		stats = szenario.getSimulation().boardStatistics();

		int playerID = szenario.getCurrentPlayer();
		szenario.executeMove(new LayMines(), createLayMinesMove());
		szenario.skipRound(playerID);

		assertEquals(1, stats.currentStatOf(playerID).passiveMineOnRock());
	}


	@Test
	void if_mine_drift_occurs_next_active_mine_operation_is_treated_as_active_and_not_drifting()
	{
		szenario = new SimulationSzenario(2, new LayMines(), new LayMines(), new ForwardOne())
			.withShipCloseBy(0,3)
			.withShipCloseBy(0, 6)
			.build();
		stats = szenario.getSimulation().boardStatistics();
		int playerID = szenario.getCurrentPlayer();

		szenario.executeMove(new LayMines(), createLayMinesMove());
		szenario.executeMove(new ForwardOne(), new ForwardMove(2));
		szenario.skipRound(playerID);

		assertEquals(1, stats.currentStatOf(playerID).passiveMineOnShip());
		szenario.executeMove(new LayMines(), createLayMinesMove());


		assertEquals(1, stats.currentStatOf(playerID).passiveMineOnShip());
		assertEquals(1, stats.currentStatOf(playerID).activeMineOnShip());
	}



	private MatchController createControllerGame(List<Card> cards, boolean withStartingBot,
												 BotStrategy strategy)
	{
		Setup setup = new Setup()
			.withStartingCards(cards)
			.withRockSpawner(new InactiveRockSpawner());
		if(withStartingBot)
		{
			ComputerPlayer player = new ClosedBot(strategy, new MoveTreeBuilder().build());
			setup.withComputerPlayers(player)
				.withHumanPlayers(1)
				.withStartingPlayer(player);
		}
		else
		{
			setup.withHumanPlayers(2);
		}

		Match match = setup.build();

		return new MatchController(match, new DummyPersistence(), 0);
	}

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
