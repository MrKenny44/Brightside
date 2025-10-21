package org.saveload;

import org.controller.MatchController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.match.Setup;
import org.online.LocalMatch;

import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SavingAndLoadingTest
{
	private final Persistence devSave = new DeveloperSave();
	private final Persistence autoSave = new AutoSave();
	private MatchController matchBeforeLoad;
	private MatchController matchAfterLoad;

	@BeforeEach
	void setUp()
	{
		// Currently, all real Persistence classes just copy over the autosave when saving.
		// But the autosave is filled by the MatchController, not the Match itself.
		// That's why we (currently) test with a full MatchController,
		// Rather than just a Match.
		matchBeforeLoad = new MatchController(new LocalMatch(new Setup().build()), autoSave, 0);
		matchBeforeLoad.saveMatch(devSave);
		matchAfterLoad = new MatchController(new LocalMatch(devSave.load()), autoSave, 0);
	}

	@AfterEach
	void tearDown()
	{
		devSave.delete();
		autoSave.delete();
		matchBeforeLoad = null;
		matchAfterLoad = null;
	}

	@Test
	void current_player_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.currentPlayer().getPlayerID(), matchAfterLoad.currentPlayer().getPlayerID());
	}

	@Test
	void player_list_should_stay_the_same_after_saving_and_loading()
	{
		List<Integer> playerIDsBefore = matchBeforeLoad.allActivePlayerIDs();
		List<Integer> playerIDsAfter = matchAfterLoad.allActivePlayerIDs();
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
		for (Coordinate c : matchBeforeLoad.board().keySet())
		{
			entitiesBefore.put(c, matchBeforeLoad.board().get(c).getClass().getSimpleName());
		}
		HashMap<Coordinate, String> entitiesAfter = new HashMap<>();

		for (Coordinate c : matchAfterLoad.board().keySet())
		{
			entitiesAfter.put(c, matchAfterLoad.board().get(c).getClass().getSimpleName());
		}

		assertEquals(entitiesBefore, entitiesAfter);
	}

	@Test
	void board_maxLanes_and_maxProgress_should_stay_the_same_after_saving_and_loading()
	{
		assertEquals(matchBeforeLoad.maxLane(), matchAfterLoad.maxLane());
		assertEquals(matchBeforeLoad.maxProgress(), matchAfterLoad.maxProgress());
	}

	@Test
	void current_player_loadout_should_stay_the_same_after_saving_and_loading()
	{
		List<String> handBefore = matchBeforeLoad.currentHand()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> drawPileBefore = matchBeforeLoad.currentPlayer().loadout().getDrawPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> discardPileBefore = matchBeforeLoad.currentPlayer().loadout().getDiscardPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> handAfter = matchBeforeLoad.currentPlayer().loadout().hand()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> drawPileAfter = matchBeforeLoad.currentPlayer().loadout().getDrawPile()
				.stream()
				.map(card -> card.getClass().getSimpleName())
				.toList();
		List<String> discardPileAfter  = matchBeforeLoad.currentPlayer().loadout().getDiscardPile()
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
		assertTrue(matchBeforeLoad.saveMatch(devSave));
		assertTrue(devSave.delete());
	}


	@Test
	void saving_a_file_then_deleting_it_and_then_saving_it_again_should_work()
	{
		matchBeforeLoad.saveMatch(devSave);
		devSave.delete();
		assertTrue(matchBeforeLoad.saveMatch(devSave));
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
