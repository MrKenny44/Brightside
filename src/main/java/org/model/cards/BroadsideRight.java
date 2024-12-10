package org.model.cards;

import org.model.Coordinate;

import java.util.List;

public class BroadsideRight  implements Card{
    @Override
    public List<Coordinate> possibleTargets(Coordinate playerPosition) {
        return List.of();
    }
}
