package org.model;

public enum MoveResult
{
	VALID,
	SPACE_IS_OCCUPIED,
	OUT_OF_BOUNDS,
	WRONG_ALIGNMENT;
	//...

	public boolean isValid()
	{
		return this.equals(MoveResult.VALID);
	}
}
