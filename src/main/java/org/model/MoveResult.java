package org.model;

public enum MoveResult
{
	VALID,
	OUT_OF_BOUNDS;
	//...

	public boolean isValid()
	{
		return this.equals(MoveResult.VALID);
	}
}
