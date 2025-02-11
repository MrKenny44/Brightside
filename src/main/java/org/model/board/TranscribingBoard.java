package org.model.board;

import org.model.entities.Entity;
import org.model.moves.Move;

public class TranscribingBoard implements MoveResolver
{

	MoveResolver delegate;
	LiveTranscript transcript;

	public TranscribingBoard(MoveResolver toDecorate)
	{
		this.delegate = toDecorate;
		this.transcript = new LiveTranscript();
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

	@Override
	public MoveResolver placeEntity(Coordinate position, Entity placedEntity)
	{
		delegate.placeEntity(position, placedEntity);
		return this;
	}


}
