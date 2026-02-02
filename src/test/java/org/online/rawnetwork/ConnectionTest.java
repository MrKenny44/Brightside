package org.online.rawnetwork;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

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
		catch(FaultyConnection e)
		{
			fail(e);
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
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}

	@Test
	void once_closed_a_connection_returns_empty_on_every_read()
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
			assertTrue(bob.read().isEmpty());
			assertTrue(bob.read().isEmpty());
			assertTrue(bob.read().isEmpty());
			alice.close();
		}
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}

	@Test
	void a_connection_listener_on_an_in_memory_connection_can_be_closed()
	{
		var connections = InMemoryConnection.createPair();
		var alice = new ConnectionListener(connections.e1());
		var bob = new ConnectionListener(connections.e2());

		try
		{
			alice.close();
			bob.close();
		}
		catch(FaultyConnection e)
		{
			fail(e);
		}
	}
}
