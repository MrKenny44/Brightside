package org.model;

public enum MoveResult
{
	VALID,
	SPACE_IS_OCCUPIED,
	OUT_OF_BOUNDS;
	//...

	public boolean isValid()
	{
		return this.equals(MoveResult.VALID);
	}
}
