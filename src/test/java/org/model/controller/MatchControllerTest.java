package org.model.controller;

import org.controller.MatchController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.*;
import org.model.entities.Mine;
import org.model.entities.Ship;
import org.model.match.Setup;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MatchControllerTest {

    private MatchController matchController;

    @BeforeEach
    void setUp() {
        matchController = new Setup().withRockSpawner(new InactiveRockSpawner()).build();
    }

    @AfterEach
    void tearDown() {
        matchController = null;
    }


    @Test
    void variables_should_be_null_on_setup() {
        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void target_coordinate_amount_should_be_based_on_selected_card() {
        matchController.chooseCard(new LayMines());
        int targetCount = matchController.getRequiredFields();
        assertEquals(2, targetCount);
        assertEquals(LayMines.class, matchController.getLockedCard().getClass());

        matchController.chooseCard(new Steer());
        targetCount = matchController.getRequiredFields();
        assertEquals(1, targetCount);
        assertEquals(Steer.class, matchController.getLockedCard().getClass());

        matchController.chooseCard(new ForwardOne());
        targetCount = matchController.getRequiredFields();
        assertEquals(0, targetCount);
        assertNull(matchController.getLockedCard());
    }

    @Test
    void playing_broadside_left_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new BroadsideLeft());

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void playing_broadside_right_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new BroadsideRight());

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void playing_forward_one_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new ForwardOne());

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void playing_forward_two_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new ForwardTwo());

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_target_after_playing_hook_should_execute_move_and_restore_gui_params_to_default() {
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.getMatch().getBoard().placeEntity(new Coordinate(currentPlayerPosition.lane() + 1, currentPlayerPosition.progress() + 2), new Ship(67));
        matchController.chooseCard(new Hook());
        matchController.setTarget(new Coordinate(currentPlayerPosition.lane() + 1, currentPlayerPosition.progress() + 2));

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_two_targets_after_playing_lay_mines_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new LayMines());
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.setTarget(new Coordinate(1, currentPlayerPosition.progress() + 4));
        matchController.setTarget(new Coordinate(2, currentPlayerPosition.progress() + 4));

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_target_that_is_a_ship_after_playing_maneuver_should_execute_move_and_restore_gui_params_to_default() {
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.getMatch().getBoard().placeEntity(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1), new Ship(98));
        matchController.chooseCard(new Maneuver());
        matchController.setTarget(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 2));

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_target_that_is_a_mine_after_playing_maneuver_should_execute_move_and_restore_gui_params_to_default() {
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.getMatch().getBoard().placeEntity(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1), new Mine());
        matchController.chooseCard(new Maneuver());
        matchController.setTarget(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 2));

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_target_after_playing_ram_should_execute_move_and_restore_gui_params_to_default() {
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.getMatch().getBoard().placeEntity(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1), new Ship(46));
        matchController.chooseCard(new Ram());
        matchController.setTarget(new Coordinate(currentPlayerPosition.lane(), currentPlayerPosition.progress() + 1));

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }

    @Test
    void choosing_target_after_playing_steer_should_execute_move_and_restore_gui_params_to_default() {
        matchController.chooseCard(new Steer());
        matchController.setTarget(matchController.getPossibleTargets().getFirst());

        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
        assertEquals(0, matchController.getTargetIndex());
    }


    @Test
    void choosing_the_same_Coordinate_for_laymines_twice_should_remove_it_from_targets() {
        matchController.chooseCard(new LayMines());
        Coordinate currentPlayerPosition = matchController.getMatch().getCurrentPlayerPosition();
        matchController.setTarget(new Coordinate(2, currentPlayerPosition.progress() + 4));
        // Remove the first target
        matchController.setTarget(new Coordinate(2, currentPlayerPosition.progress() + 4));

        matchController.setTarget(new Coordinate(1, currentPlayerPosition.progress() + 4));

        assertEquals(new Coordinate(1, currentPlayerPosition.progress() + 4), matchController.getTargets()[0]);
        assertNull(matchController.getTargets()[1]);
    }

    @Test
    void choosing_card_that_is_not_currently_playable_should_set_requiredFields_to_minus_one() {
        matchController.chooseCard(new Hook());
        assertEquals(-1, matchController.getRequiredFields());
    }

    @Test
    void ending_all_turns_should_start_a_new_round() {
        for(int i = 0; i < matchController.getMatch().getActivePlayers().size(); i++) {
            matchController.endTurn();
        }
        assertEquals(2, matchController.rounds());
    }

    @Test
    void setting_hover_targets_should_set_hover_targets()
    {
        Card c = new ForwardOne();
        matchController.setHoverTargets(c);
        List<Coordinate> hoverTargets = matchController.getHoverTargets();
        List<Coordinate> possibleTargets = c.possibleTargets(matchController.getMatch().getBoard(),
                matchController.getMatch().getCurrentPlayerPosition(),
                matchController.getCurrentPlayer().getPlayerID());

        assertEquals(hoverTargets.size(), possibleTargets.size());
        assertEquals(hoverTargets.getFirst(), possibleTargets.getFirst());
    }

    @Test
    void hovering_over_nothing_should_remove_hover_targets()
    {
        Card c = new LayMines();
        matchController.chooseCard(c);
        matchController.setHoverTargets(null);
        assertEquals(0, matchController.getHoverTargets().size());
    }

    @Test
    void hovering_over_different_card_than_locked_should_reset_gui_parameters()
    {
        Card c = new LayMines();
        matchController.chooseCard(c);
        matchController.setHoverTargets(new ForwardOne());
        assertEquals(-1, matchController.getRequiredFields());
        assertEquals(0, matchController.getTargetIndex());
        assertEquals(0 , matchController.getPossibleTargets().size());
        assertNull(matchController.getLockedCard());
        assertNull(matchController.getTargets());
    }


}
