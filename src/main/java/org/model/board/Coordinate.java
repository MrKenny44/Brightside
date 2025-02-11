package org.model.board;

public record Coordinate (int lane, int progress)
{
    public Coordinate plus(Direction direction)
    {
        return direction.appliedTo(this);
    }

    boolean isNeighborsWith(Coordinate other)
    {
        return Math.abs(this.lane() - other.lane()) <= 1 && Math.abs(this.progress() - other.progress()) <= 1;
    }

	public String transcribe()
	{
		return "[%d %d]".formatted(lane, progress);
	}
}
