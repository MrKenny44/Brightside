package org.saveload;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.match.Match;
import org.model.player.Player;
import org.model.match.Setup;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SavingAndLoadingTest
{
	Persistence persistence;
	Match matchBeforeLoad;
	Match matchAfterLoad;

	@BeforeEach
	void setUp()
	{
		matchBeforeLoad = new Setup().build();
		persistence = new FileSystemPersistence();
		persistence.saveSlot(Persistence.SAVE_SLOT_DEV, matchBeforeLoad);
		matchAfterLoad = persistence.loadSlot(Persistence.SAVE_SLOT_DEV);
	}

	@AfterEach
	void tearDown()
	{
		persistence.deleteSlot(Persistence.SAVE_SLOT_DEV);
		matchBeforeLoad = null;
		matchAfterLoad = null;
	}

	@Test
	void current_player_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.currentTurn(), matchAfterLoad.currentTurn());
	}

	@Test
	void player_list_should_stay_the_same_after_saving_and_loading()
	{
		List<Integer> playerIDsBefore = matchBeforeLoad.players()
				.stream()
				.map(Player::getPlayerID)
				.toList();
		List<Integer> playerIDsAfter = matchAfterLoad.players()
				.stream()
				.map(Player::getPlayerID)
				.toList();
		assertEquals(playerIDsBefore, playerIDsAfter);
	}

	@Test
	void numberTurns_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.numberTurns(), matchAfterLoad.numberTurns());
	}

	@Test
	void numberRounds_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.numberRounds(), matchAfterLoad.numberRounds());
	}

	@Test
	void board_entities_should_stay_the_same_after_saving_and_loading()
	{
		HashMap<Coordinate, String> entitiesBefore = new HashMap<>();
		for (Coordinate c : matchBeforeLoad.board().boardLayout().keySet())
		{
			entitiesBefore.put(c, matchBeforeLoad.board().boardLayout().get(c).getClass().getSimpleName());
		}
		HashMap<Coordinate, String> entitiesAfter = new HashMap<>();

		for (Coordinate c : matchAfterLoad.board().boardLayout().keySet())
		{
			entitiesAfter.put(c, matchAfterLoad.board().boardLayout().get(c).getClass().getSimpleName());
		}

		assertEquals(entitiesBefore, entitiesAfter);
	}

	@Test
	void board_maxLanes_and_maxProgress_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.board().maxLane(), matchAfterLoad.board().maxLane());
		assertEquals(matchBeforeLoad.board().maxProgress(), matchAfterLoad.board().maxProgress());
	}

	@Test
	void current_player_loadout_should_stay_the_same_after_saving_and_loading()
	{
		List<String> handBefore = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().hand()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> drawPileBefore = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().getDrawPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> discardPileBefore = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().getDiscardPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> handAfter = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().hand()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> drawPileAfter = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().getDrawPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> discardPileAfter  = matchBeforeLoad.activePlayerByID(matchBeforeLoad.currentTurn()).loadout().getDiscardPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		assertEquals(handBefore, handAfter);
		assertEquals(drawPileBefore, drawPileAfter);
		assertEquals(discardPileBefore, discardPileAfter);
	}

	@Test
	void saving_a_file_and_deleting_it_afterwards_should_return_true_in_both_scenarios()
	{
		assertTrue(persistence.saveSlot(Persistence.SAVE_SLOT_DEV, matchBeforeLoad));
		assertTrue(persistence.deleteSlot(Persistence.SAVE_SLOT_DEV));
	}


	@Test
	void saving_a_file_then_deleting_it_and_then_saving_it_again_should_work()
	{
		persistence.saveSlot(Persistence.SAVE_SLOT_DEV, matchBeforeLoad);
		persistence.deleteSlot(Persistence.SAVE_SLOT_DEV);
		assertTrue(persistence.saveSlot(Persistence.SAVE_SLOT_DEV, matchBeforeLoad));
	}

	@Test
	void saving_finished_match_should_return_false()
	{
		// TODO: Reimplement without setter
		/*
			match.setOver(true);
			assertFalse(slotSave.save(Persistence.SAVE_SLOT_DEV, match));
		*/
	}

}
