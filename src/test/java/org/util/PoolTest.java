package org.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PoolTest
{
	@Test
	void deactivating_elements_meeting_the_given_condition_moves_them_from_the_active_to_the_inactive_pool()
	{
		var pool = new Pool<Integer>();
		pool.putActive(1);
		pool.putActive(2);
		pool.putActive(3);
		pool.putActive(4);

		pool.deactivateWhere(i -> i % 2 == 0);

		assertEquals(2, pool.inactives().size());
		assertTrue(pool.inactives().contains(2));
		assertTrue(pool.inactives().contains(4));

		assertEquals(2, pool.actives().size());
		assertTrue(pool.actives().contains(1));
		assertTrue(pool.actives().contains(3));
	}

	@Test
	void deactivating_elements_meeting_the_given_condition_behaves_as_expected_when_all_elements_meet_the_condition()
	{
		var pool = new Pool<Integer>();
		pool.putActive(2);
		pool.putActive(4);
		pool.putActive(6);

		pool.deactivateWhere(i -> i % 2 == 0);

		assertEquals(0, pool.actives().size());

		assertEquals(3, pool.inactives().size());
		assertTrue(pool.inactives().contains(2));
		assertTrue(pool.inactives().contains(4));
		assertTrue(pool.inactives().contains(6));
	}

	@Test
	void activating_elements_meeting_the_given_condition_moves_them_from_the_inactive_to_the_active_pool()
	{
		var pool = new Pool<Integer>();
		pool.putInactive(1);
		pool.putInactive(2);
		pool.putInactive(3);
		pool.putInactive(4);

		pool.activateWhere(i -> i % 2 == 0);

		assertEquals(2, pool.inactives().size());
		assertTrue(pool.inactives().contains(1));
		assertTrue(pool.inactives().contains(3));

		assertEquals(2, pool.actives().size());
		assertTrue(pool.actives().contains(2));
		assertTrue(pool.actives().contains(4));
	}

	@Test
	void activating_elements_meeting_the_given_condition_behaves_as_expected_when_all_elements_meet_the_condition()
	{
		var pool = new Pool<Integer>();
		pool.putInactive(2);
		pool.putInactive(4);
		pool.putInactive(6);

		pool.activateWhere(i -> i % 2 == 0);

		assertEquals(0, pool.inactives().size());

		assertEquals(3, pool.actives().size());
		assertTrue(pool.actives().contains(2));
		assertTrue(pool.actives().contains(4));
		assertTrue(pool.actives().contains(6));
	}
}
