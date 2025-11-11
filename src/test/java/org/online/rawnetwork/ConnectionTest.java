package org.online.rawnetwork;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ConnectionTest
{
	@Test
	void messages_can_be_sent_from_one_end_of_an_in_memory_connection_to_the_other()
	{
		var connections = InMemoryConnection.createPair();
		var alice = connections.e1();
		var bob = connections.e2();

		try(alice; bob)
		{
			alice.sendLine("hi there");
			bob.sendLine(":)");
			assertTrue(bob.readLine().filter(msg -> msg.equals("hi there")).isPresent());
			assertTrue(alice.readLine().filter(msg -> msg.equals(":)")).isPresent());

		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}

	@Test
	void when_there_are_no_unread_messages_reading_will_yield_an_empty_result()
	{
		var connections = InMemoryConnection.createPair();
		var alice = connections.e1();
		var bob = connections.e2();

		try(alice; bob)
		{
			alice.sendLine("hi there");
			assertTrue(bob.readLine().filter(msg -> msg.equals("hi there")).isPresent());
			assertTrue(bob.readLine().isEmpty());
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}

	@Test
	void a_closed_end_of_an_in_memory_connection_will_flush_out_all_messages_sent_to_it_before_returning_empty()
	{
		var connections = InMemoryConnection.createPair();
		var alice = connections.e1();
		var bob = connections.e2();

		try
		{
			alice.sendLine("1");
			alice.sendLine("2");
			alice.sendLine("3");
			bob.close();
			assertTrue(bob.readLine().filter(msg -> msg.equals("1")).isPresent());
			assertTrue(bob.readLine().filter(msg -> msg.equals("2")).isPresent());
			assertTrue(bob.readLine().filter(msg -> msg.equals("3")).isPresent());
			assertTrue(bob.readLine().isEmpty());
			alice.close();
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}

	@Test
	void a_closed_connection_listener_listening_on_an_in_memory_connection_will_flush_out_all_messages_sent_to_it_before_returning_empty()
	{
		var connections = InMemoryConnection.createPair();
		var alice = new ConnectionListener(connections.e1());
		var bob = new ConnectionListener(connections.e2());

		try
		{
			alice.sendLine("1");
			alice.sendLine("2");
			alice.sendLine("3");
			bob.close();
			assertTrue(bob.readLine().filter(msg -> msg.equals("1")).isPresent());
			assertTrue(bob.readLine().filter(msg -> msg.equals("2")).isPresent());
			assertTrue(bob.readLine().filter(msg -> msg.equals("3")).isPresent());
			assertTrue(bob.readLine().isEmpty());
			alice.close();
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}
}
