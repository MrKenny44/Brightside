package org.model;

public record Coordinate (int lane, int progress)
{
    Coordinate plus(Direction direction)
    {
        return direction.appliedTo(this);
    }
}
