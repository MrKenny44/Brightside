package org.model;

import java.io.Serializable;

public record Coordinate (int lane, int progress)
{
    Coordinate plus(Direction direction)
    {
        return direction.appliedTo(this);
    }

    boolean isNeighborsWith(Coordinate other)
    {
        return Math.abs(this.lane() - other.lane()) <= 1 && Math.abs(this.progress() - other.progress()) <= 1;
    }
}
