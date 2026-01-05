package org.online.rawnetwork;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
			alice.write("hi there");
			bob.write(":)");
			assertEquals("hi there", bob.read().orElseThrow().unwrapLine());
			assertEquals(":)", alice.read().orElseThrow().unwrapLine());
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
			alice.write("hi there");
			assertEquals("hi there", bob.read().orElseThrow().unwrapLine());
			assertTrue(bob.read().isEmpty());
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
			alice.write("1");
			alice.write("2");
			alice.write("3");
			bob.close();
			assertEquals("1", bob.read().orElseThrow().unwrapLine());
			assertEquals("2", bob.read().orElseThrow().unwrapLine());
			assertEquals("3", bob.read().orElseThrow().unwrapLine());
			assertTrue(bob.read().isEmpty());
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
			alice.write("1");
			alice.write("2");
			alice.write("3");
			bob.close();
			assertEquals("1", bob.read().orElseThrow().unwrapLine());
			assertEquals("2", bob.read().orElseThrow().unwrapLine());
			assertEquals("3", bob.read().orElseThrow().unwrapLine());
			assertInstanceOf(Connection.Fin.class, bob.read().orElseThrow());
			alice.close();
		}
		catch(FaultyConnection _)
		{
			fail();
		}
	}
}
