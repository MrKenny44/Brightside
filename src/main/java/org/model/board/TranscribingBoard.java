package org.model.board;

import org.model.moves.Move;

public class TranscribingBoard implements MoveResolver
{

	MoveResolver delegate;
	LiveTranscript transcript;

	public TranscribingBoard(MoveResolver toDecorate)
	{
		this.delegate = toDecorate;
	}

	public LiveTranscript getTranscript()
	{
		return this.transcript;
	}

	@Override
	public MoveResolver makeMove(Move move, int playerID)
	{
		transcript.appendLine("Player %d: %s".formatted(playerID, move.transcribe()));
		delegate.makeMove(move, playerID);
		return this;
	}

}
