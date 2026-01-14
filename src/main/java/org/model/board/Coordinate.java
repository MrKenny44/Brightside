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

	/**
	 * returns if coordinate is in specified bounds with minimum lane of 1, minimum progress of 1
	 * including value of laneBound and value of progressBound
	 * @param laneBound included max value of lane as bound
	 * @param progressBound included max value of progress as bound
	 * @return true if lane in [1 ; laneBound] AND progress in [1 ; progressBound]
	 */
	public boolean isInBounds(int laneBound, int progressBound)
	{
		return this.lane > 0 && this.lane <= laneBound
			&& this.progress > 0 && this.progress <= progressBound;
	}
}
