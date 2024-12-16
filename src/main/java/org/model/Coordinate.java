package org.model;

import java.io.Serializable;

public record Coordinate (int lane, int progress)
{
    Coordinate plus(Direction direction)
    {
        return direction.appliedTo(this);
    }
}
