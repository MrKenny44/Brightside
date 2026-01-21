package org.model.board;

public record Coordinate (int lane, int progress)
{
    public Coordinate plus(Direction direction)
    {
        return direction.appliedTo(this);
    }

    boolean isNeighborsWith(Coordinate other)
    {
    	return Direction.streamAll()
			.anyMatch(direction -> this.plus(direction).equals(other));
    }

	//Here's hoping that no board will ever be wider than 26 spaces.
	private char laneAsLetter()
	{
		return (char)(lane + 64);
	}

	public String transcribe()
	{
		return "%c%d".formatted(laneAsLetter(), progress);
	}

}
