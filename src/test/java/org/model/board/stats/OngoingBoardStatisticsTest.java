package org.model.board.stats;

import org.controller.MatchController;
import org.junit.jupiter.api.Test;
import org.model.SimulationSzenario;
import org.model.board.Coordinate;
import org.model.board.Direction;
import org.model.cards.BroadsideLeft;
import org.model.cards.*;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.match.MatchSimulation;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.Waiting;
import org.online.LocalMatch;
import org.online.MatchProxy;
import org.saveload.DummyPersistence;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OngoingBoardStatisticsTest
{

    /**
     all cards:
     new ForwardOne(), new ForwardOne(), new ForwardTwo(), new Steer(), new Steer(),
     new Steer(), new LayMines(), new Hook(), new Ram(), new Maneuver(),
     new BroadsideRight(), new BroadsideLeft()
     */
    MatchSimulation szenario;


    /// MOVES PLAYED

    @Test
    void if_hook_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new Hook())
                .withShipCloseBy(0,1)
                .withShipCloseBy(1,2)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+2);
        szenario.executeMove(new Hook(), new HookMove(target));
        assertEquals(1, findCountOfMove(HookMove.class.getSimpleName()));
    }

    @Test
    void if_maneuver_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2,
                new Maneuver())
                .withShipCloseBy(0,1)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(1, findCountOfMove(ManeuverMove.class.getSimpleName()));
    }

    @Test
    void if_ram_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new Ram(), new ForwardOne())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(0,-1)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(1, findCountOfMove(RamMove.class.getSimpleName()));
    }

    @Test
    void if_steer_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new Steer())
                .build();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(1, findCountOfMove(SteerMove.class.getSimpleName()));
    }

    @Test
    void if_layMines_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new LayMines())
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, findCountOfMove(LayMinesMove.class.getSimpleName()));
    }

    @Test
    void if_broadside_right_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new BroadsideRight())
                .build();
        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        assertEquals(1, findCountOfMove(BroadsideMove.class.getSimpleName()));
    }

    @Test
    void if_broadside_left_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new BroadsideLeft())
                .build();
        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        assertEquals(1, findCountOfMove(BroadsideMove.class.getSimpleName()));
    }

    @Test
    void if_forward_one_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
                .build();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(1, findCountOfMove(ForwardMove.class.getSimpleName()));
    }

    @Test
    void if_forward_two_move_is_being_played_number_increments()
    {
        szenario = new SimulationSzenario(2, new ForwardTwo())
                .build();
        szenario.executeMove(new ForwardTwo(), new ForwardMove(2));
        assertEquals(1, findCountOfMove(ForwardMove.class.getSimpleName()));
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
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(4, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(5, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(6, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(7, playerStats(szenario.getCurrentPlayer()).forwardMovements());
    }

    @Test
    void moving_backward_by_card_interaction_does_not_increment_forwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
                .draw(10)
                .forwardCurrentPlayer(5)
                .withShipCloseBy(0,-1)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(5, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(5, playerStats(szenario.getCurrentPlayer()).forwardMovements());
    }

    @Test
    void moving_backward_by_being_hooked_does_not_increment_forwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        szenario.getSimulation().endTurn();
        assertEquals(3, playerStats(szenario.getCurrentPlayer()).forwardMovements());
    }

    @Test
    void moving_backward_by_being_broadsided_does_not_increment_forwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        szenario.getSimulation().endTurn();
        assertEquals(3, playerStats(szenario.getCurrentPlayer()).forwardMovements());
    }

    @Test
    void moving_backward_by_entity_interactions_does_not_increment_forwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(0,1)
                .withRockCloseBy(0,2)
                .build();

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(3, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        assertEquals(6, playerStats(szenario.getCurrentPlayer()).forwardMovements());
    }

    @Test
    void moving_sideways_does_not_increment_forwardMovements()
    {
        szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
                .draw(10)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).forwardMovements());

        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.LEFT));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).forwardMovements());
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
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
    }

    @Test
    void moving_backward_by_card_interaction_does_increment_backwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
                .draw(10)
                .forwardCurrentPlayer(5)
                .withShipCloseBy(0,-1)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(3, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
    }

    @Test
    void moving_backward_by_being_hooked_does_increment_backwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
    }

    @Test
    void moving_backward_by_being_broadsided_does_increment_backwardMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        szenario.getSimulation().endTurn();
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
    }

    @Test
    void moving_backward_by_entity_interactions_does_increment_backwardsMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(0,1)
                .withRockCloseBy(0,2)
                .build();

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        assertEquals(4, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
    }

    @Test
    void moving_sideways_does_not_increment_backwardsMovements()
    {
        szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
                .draw(10)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());

        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.LEFT));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).backwardsMovements());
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
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()-1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }

    @Test
    void moving_backward_by_card_interaction_does_not_increment_sidewaysMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Ram(), new Maneuver())
                .draw(10)
                .forwardCurrentPlayer(5)
                .withShipCloseBy(0,-1)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane(), playerPosition.progress()-2);
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane(), playerPosition.progress()+1);
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }

    @Test
    void moving_backward_by_being_hooked_does_not_increment_sidewaysMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+3);
        szenario.executeMove(new Hook(), new HookMove(target));
        szenario.getSimulation().endTurn();
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }

    @Test
    void moving_backward_by_being_broadsided_does_not_increment_sidewaysMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft())
                .forwardCurrentPlayer(3)
                .build();

        szenario.getSimulation().endTurn();
        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        szenario.getSimulation().endTurn();
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }

    @Test
    void moving_backward_by_entity_interactions_does_increment_sidewaysMovements()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(2)
                .withMineCloseBy(0,1)
                .withRockCloseBy(0,2)
                .build();

        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        szenario.executeMove(new ForwardOne(), new ForwardMove(3));
        assertEquals(0, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }

    @Test
    void moving_sideways_increments_SidewaysMovements()
    {
        szenario = new SimulationSzenario(2, new Steer(), new Maneuver(), new Ram(), new BroadsideRight(), new BroadsideLeft())
                .draw(10)
                .build();

        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+2, playerPosition.progress());
        szenario.executeMove(new Maneuver(), new ManeuverMove(target));
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(3, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        playerPosition = szenario.getCurrentPlayerPosition();
        target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+1);
        szenario.executeMove(new Steer(), new SteerMove(target));
        assertEquals(4, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        assertEquals(5, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());

        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        assertEquals(6, playerStats(szenario.getCurrentPlayer()).sidewaysMovements());
    }


    /// PATH WALKED

    @Test
    void moving_in_any_direction_increments_pathWalked()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideLeft(), new BroadsideRight(), new ForwardOne())
                .draw(4)
                .forwardCurrentPlayer(1)
                .withRockCloseBy(0,1)
                .build();
        szenario.executeMove(new BroadsideLeft(), new BroadsideMove(Direction.LEFT));
        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));

        // 1 nach vorne (setup), 1 nach vorne (Forward) 2 nach hinten (Rock), 1 links, 1 rechts
        assertEquals(6, playerStats(szenario.getCurrentPlayer()).pathWalked());
    }

    @Test
    void moving_straight_to_finish_line_with_one_collision_sets_path_walked_to_board_size_plus_three()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne(), new ForwardOne())
                .draw(2)
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -3)
                .withRockCloseBy(0,1)
                .build();
        int playerID = szenario.getCurrentPlayer();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        szenario.executeMove(new ForwardOne(), new ForwardMove(6));
        // walking to finish + 2 setback + 1 cause moved on obstacle position
        assertEquals(Setup.MINIMUM_BOARD_PROGRESS +3, playerStats(playerID).pathWalked());
    }

    /// TURNS PLAYED

    @Test
    void at_end_of_each_turn_TurnsPlayed_is_incremented()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
                .build();
        int playerID = szenario.getCurrentPlayer();
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(playerID).turnsPlayed());
    }

    /// INACTIVE TURNS

    @Test
    void if_player_does_not_play_a_move_in_turn_inactiveTurns_is_incremented()
    {
        ComputerPlayer inactive = new ClosedBot(new Waiting());
        MatchProxy matchProxy = new Setup()
            .withHumanPlayers(1)
            .withComputerPlayers(List.of(inactive))
            .withStartingPlayer(inactive)
            .build();
        MatchController controller = new MatchController(matchProxy, new DummyPersistence(), 0);
        controller.startMatch();
        while(controller.currentPlayerIsComputer())
        {
            controller.refreshBots();
        }
        assertEquals(
        	1,
        	controller.boardStatistics().orElseThrow()
        	.playerStats(inactive.getPlayerID())
            .inactiveTurns());
    }

    /// HITS ON SHIPS

    @Test
    void broadside_on_ship_increments_hitsOnShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
                .build();
        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).hitsOnShips());
    }

    @Test
    void ram_on_ship_increments_hitsOnShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Ram())
                .forwardCurrentPlayer(1)
                .withShipCloseBy(1,0)
                .build();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).hitsOnShips());
    }

    @Test
    void hook_on_ship_increments_hitsOnShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
                .withShipCloseBy(1,2)
                .build();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress()+2);
        szenario.executeMove(new Hook(), new HookMove(target));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).hitsOnShips());
    }

    /// TARGETED BY SHIPS

    @Test
    void being_target_of_broadside_increments_targetedByShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new BroadsideRight())
                .build();
        szenario.executeMove(new BroadsideRight(), new BroadsideMove(Direction.RIGHT));
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).targetedByShips());
    }

    @Test
    void being_target_of_ram_increments_targetedByShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Ram())
                .build();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()+1, playerPosition.progress());
        szenario.executeMove(new Ram(), new RamMove(target));
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).targetedByShips());
    }

    @Test
    void being_target_of_hook_increments_targetedByShips()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new Hook())
                .forwardCurrentPlayer(2)
                .build();
        szenario.getSimulation().endTurn();
        Coordinate playerPosition = szenario.getCurrentPlayerPosition();
        Coordinate target = new Coordinate(playerPosition.lane()-1, playerPosition.progress()+2);
        szenario.executeMove(new Hook(), new HookMove(target));
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).targetedByShips());
    }

    /// CLEAR MINES

    @Test
    void destruction_of_mine_by_mine_increments_clearMines()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
                .withMineCloseBy(0,4)
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).clearMines());
    }

    @Test
    void destruction_of_rock_by_mine_increments_clearMines()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
                .withRockCloseBy(0,4)
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).clearMines());
    }

    /// DESTROYED MINES

    @Test
    void destruction_of_mine_by_mine_increments_destroyedMines()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
                .withMineCloseBy(0,4)
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).destroyedMines());
    }

    @Test
    void destruction_of_rock_by_mine_increments_destroyedRocks()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
                .withRockCloseBy(0,4)
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).destroyedRocks());
    }

    /// DAMAGE MINES

    @Test
    void hitting_ship_with_mine_increments_damageMines()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new LayMines())
                .withShipCloseBy(0,4)
                .build();
        szenario.executeMove(new LayMines(), createLayMinesMove());
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).damageMines());
    }

    /// MINE COLLISIONS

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
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).mineCollisions());
    }

    @Test
    void getting_hit_by_mine_via_mine_drift_increments_mineCollisions()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
                .withMineCloseBy(0,1)
                .build();
        szenario.getSimulation().endTurn();
        szenario.getSimulation().endTurn();
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).mineCollisions());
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
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).mineCollisions());
    }

    @Test
    void pathing_into_mine_increments_mineCollisions()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
            .withMineCloseBy(0,1)
            .build();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).mineCollisions());
    }

    /// ROCK COLLISIONS

    @Test
    void pathing_into_rock_increments_rockCollisions()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
                .withRockCloseBy(0,1)
                .build();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).rockCollisions());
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
        assertEquals(1, playerStats(szenario.getCurrentPlayer()).rockCollisions());
    }

    /// PLACE

    @Test
    void finishing_sets_players_place()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
                .build();
        int playerID = szenario.getCurrentPlayer();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(1, playerStats(playerID).place());
    }

    @Test
    void place_of_player_that_does_not_reach_finish_line_is_last()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .forwardCurrentPlayer(Setup.MINIMUM_BOARD_PROGRESS -2)
                .build();
        szenario.executeMove(new ForwardOne(), new ForwardMove(1));
        assertEquals(2, playerStats(szenario.getCurrentPlayer()).place());
    }

    /// placesAtEndOfTurn und placesAtEndOfTurnInActives

    @Test
    void places_at_the_end_of_a_turn_are_properly_added_into_a_list_with_the_size_of_turnsPlayed()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
            .build();
        int playerID = szenario.getCurrentPlayer();
        szenario.executeMove(new ForwardOne(), new ForwardMove(Setup.MINIMUM_BOARD_PROGRESS));
        assertEquals(playerStats(playerID).turnsPlayed(),
            playerStats(playerID).placesAtEndOfTurn().size());
        assertEquals(playerStats(playerID).turnsPlayed(),
            playerStats(playerID).placesAtEndOfTurnInActives().size());
    }

	@Test
	void places_at_the_end_of_a_turn_are_correctly_added_into_the_specified_lists()
	{
		szenario = new SimulationSzenario(2, new ForwardTwo())
			.withShipCloseBy(1,1)
			.build();
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();
		szenario.getSimulation().endTurn();
		szenario.executeMove(new ForwardTwo(), new ForwardMove(2));
		szenario.getSimulation().endTurn();

		assertEquals(List.of(2,1), playerStats(playerID).placesAtEndOfTurn());
		assertEquals(List.of(2,1), playerStats(playerID).placesAtEndOfTurnInActives());
	}

	@Test
	void place_gets_correctly_added_into_the_places_at_the_end_of_a_turn_list_when_somebody_wins()
	{
		szenario = new SimulationSzenario(3, new ForwardOne(), new ForwardOne())
			.build();

		// round 1
		szenario.getSimulation().endTurn();
		szenario.getSimulation().endTurn();
		szenario.getSimulation().endTurn();

		// round 2
		szenario.executeMove(new ForwardOne(), new ForwardMove(20));
		int playerID = szenario.getCurrentPlayer();
		szenario.getSimulation().endTurn();
		szenario.getSimulation().endTurn();

		assertEquals(List.of(1, 2), playerStats(playerID).placesAtEndOfTurn());
		assertEquals(List.of(1, 1), playerStats(playerID).placesAtEndOfTurnInActives());
	}

	///  AVG_PLACE und AVG_PLACE_IN_ACTIVES

    @Test
    void avg_place_is_calculated_correctly()
    {
        szenario = new SimulationSzenario(2, new ForwardOne())
            .build();

		int playerID = szenario.getCurrentPlayer();
		playerStats(playerID).placesAtEndOfTurn = List.of(1,2,3,4);
		playerStats(playerID).turnsPlayed = 4;
		assertEquals(2, playerStats(playerID).averagePlaceDuringMatch());

		playerStats(playerID).placesAtEndOfTurn = List.of(1,2,3);
		playerStats(playerID).turnsPlayed = 3;
		assertEquals(2, playerStats(playerID).averagePlaceDuringMatch());
    }

	@Test
	void avg_place_in_actives_is_calculated_correctly()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.build();

		int playerID = szenario.getCurrentPlayer();
		playerStats(playerID).placesAtEndOfTurnInActives = List.of(1,2,3,4);
		playerStats(playerID).turnsPlayed = 4;
		assertEquals(2, playerStats(playerID).averagePlaceInActives());

		playerStats(playerID).placesAtEndOfTurnInActives = List.of(1,2,3);
		playerStats(playerID).turnsPlayed = 3;
		assertEquals(2, playerStats(playerID).averagePlaceInActives());
	}

    /// TIMES PLAYER WAS LEADING

	@Test
	void times_player_lead_is_incremented_correctly_when_a_player_ends_the_turn_while_being_first_place()
	{
		szenario = new SimulationSzenario(2, new ForwardOne())
			.build();

		int playerID = szenario.getCurrentPlayer();
		playerStats(playerID).placesAtEndOfTurnInActives = List.of(1,2,3,1,4);
		playerStats(playerID).turnsPlayed = playerStats(playerID).placesAtEndOfTurnInActives.size();
		assertEquals(2, playerStats(playerID).amountOfLeadingPositions());
	}

	/// PROCESSING TIMES

    @Test
    void if_player_is_cpu_computing_times_are_collected_in_processingTimes()
    {
        szenario = new SimulationSzenario(1, 1, new ForwardOne(), new ForwardTwo())
                .build();
        MatchController controller
        	= new MatchController(
                new LocalMatch(
                    szenario.getSimulation()
                ),
        		new DummyPersistence(),
        		0);
        int playerID = szenario.getCurrentPlayer();
        controller.startMatch();
        while(controller.currentPlayerIsComputer())
        {
            controller.refreshBots();
        }
        assertEquals(1, playerStats(playerID).processingTimes.size());
    }

    @Test
    void cpu_players_amount_of_processing_times_equals_the_amount_of_turnsPlayed()
    {
        szenario = new SimulationSzenario(0, 2,
            new ForwardTwo(), new ForwardTwo(),
            new ForwardTwo(), new ForwardTwo())
            .draw(4)
            .build();
        MatchController controller
        	= new MatchController(
                new LocalMatch(
                    szenario.getSimulation()
                )
            , new DummyPersistence(), 0);
        int playerID = szenario.getCurrentPlayer();
        controller.startMatch();
        while (!controller.isMatchOver())
        {
            controller.refreshBots();
        }
        assertEquals(playerStats(playerID).turnsPlayed, playerStats(playerID).processingTimes.size());
    }

    @Test
    void mean_processing_times_is_calculated_correctly()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .build();
        int playerID = szenario.getCurrentPlayer();
        BoardStatistics statistics = szenario.getSimulation().boardStatistics().orElseThrow();
        statistics.collectProcessingTime(playerID, 10);
        statistics.collectProcessingTime(playerID, 10);
        statistics.collectProcessingTime(playerID, 10);
        statistics.collectProcessingTime(playerID, 10);
        statistics.collectProcessingTime(playerID, 60);
        assertEquals(20, playerStats(playerID).meanProcessingTime());
    }

    @Test
    void median_processing_times_is_calculated_correctly()
    {
        szenario = new SimulationSzenario(2, new ForwardOne(), new ForwardOne())
                .build();
        int playerID = szenario.getCurrentPlayer();
        BoardStatistics statistics = szenario.getSimulation().boardStatistics().orElseThrow();
        statistics.collectProcessingTime(playerID, 10); // index 3 von 6!
        statistics.collectProcessingTime(playerID, 11);
        statistics.collectProcessingTime(playerID, 8);
        statistics.collectProcessingTime(playerID, 9);
        statistics.collectProcessingTime(playerID, 9);
        statistics.collectProcessingTime(playerID, 12);
        assertEquals(10, playerStats(playerID).medianProcessingTime());
    }



    private int findCountOfMove (String simpleName)
    {
        return szenario
                .getSimulation()
                .boardStatistics().orElseThrow()
                .playerStats(szenario.getCurrentPlayer())
                .movesPlayed()
                .get(simpleName);
    }

    private PlayerStatistics playerStats(int id)
    {
        return szenario
                .getSimulation()
                .boardStatistics().orElseThrow()
                .playerStats(id);
    }

    private LayMinesMove createLayMinesMove()
    {
        Coordinate target1 = new Coordinate(szenario.getCurrentPlayerPosition().lane(),
                szenario.getCurrentPlayerPosition().progress()+4);
        Coordinate target2 = new Coordinate(szenario.getCurrentPlayerPosition().lane() + 1,
                szenario.getCurrentPlayerPosition().progress()+4);
        return new LayMinesMove(new Coordinate[]{target1,target2});
    }
}
