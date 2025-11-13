package org.model.board;

import org.junit.jupiter.api.Test;
import org.model.entities.Ship;
import org.model.moves.*;

import static org.junit.jupiter.api.Assertions.*;

class TranscriptionTest
{
	@Test void
	transcribing_a_broadside_move_names_the_move_and_the_direction_of_firing()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));

		board.placeEntity(new Coordinate(2,2), new Ship(0))
				.makeMove(new BroadsideMove(Direction.LEFT), 0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Breitseite") && transcript.contains("links"));
	}

	@Test void
	transcribing_a_forward_move_lists_the_individual_steps()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(3,4), new Ship(0))
				.makeMove(new ForwardMove(2), 0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Bewegen") && transcript.contains("vorne,vorne"));
	}

	@Test void
	transcribing_a_hook_move_names_the_move_and_target_position()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(2,4), new Ship(0))
				.placeEntity(new Coordinate(3,6), new Ship(1))
				.makeMove(new HookMove(new Coordinate(3,6)), 0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Haken") && transcript.contains("C6"));
	}

	@Test void
	transcribing_a_mine_laying_move_names_the_move_and_lists_target_positions()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));

		var targets = new Coordinate[]
		{
			new Coordinate(1,8),
			new Coordinate(4,8)
		};

		board.placeEntity(new Coordinate(2,4), new Ship(0))
				.makeMove(new LayMinesMove(targets), 0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Minen")
				&& transcript.contains("A8")
				&& transcript.contains("D8"));
	}

	@Test void
	transcribing_a_maneuver_move_names_the_move_and_target_position()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(2,4), new Ship(0))
				.placeEntity(new Coordinate(2,5), new Ship(1))
				.makeMove(new ManeuverMove(new Coordinate(2,6)),0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Manövrieren")
				&& transcript.contains("B6"));
	}

	@Test void
	transcribing_a_ramming_move_names_the_move_and_the_target_position()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(2,4), new Ship(0))
				.placeEntity(new Coordinate(2,5), new Ship(1))
				.makeMove(new RamMove(new Coordinate(2,5)),0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Ramme")
				&& transcript.contains("B5"));
	}

	@Test void
	transcribing_a_steering_move_names_the_move_and_the_target_position()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(2,4), new Ship(0))
				.makeMove(new SteerMove(new Coordinate(3,5)),0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Steuern")
				&& transcript.contains("C5"));

	}

	@Test void
	every_move_done_on_a_transcribing_board_is_transcribed()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));

		board.placeEntity(new Coordinate(3,3), new Ship(0))
				.makeMove(new SteerMove(new Coordinate(4,4)), 0).e1()
				.makeMove(new ForwardMove(1), 0).e1()
				.makeMove(new BroadsideMove(Direction.LEFT), 0);

		var transcript = board.transcribe();

		assertTrue(transcript.contains("Steuern")
				&& transcript.contains("Bewegen")
				&& transcript.contains("Breitseite"));
	}


	@Test void
	invalid_moves_are_not_transcribed()
	{
		var board = new TranscribingBoard(new GameBoard(5,10));
		board.placeEntity(new Coordinate(4,4), new Ship(0))
				.placeEntity(new Coordinate(4,5), new Ship(1))
				.makeMove(new ForwardMove(1), 0);

		assertTrue(board.transcribe().isEmpty());
	}

}
