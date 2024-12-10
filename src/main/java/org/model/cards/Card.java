package org.model.cards;

import org.model.Coordinate;

import java.util.List;

public interface Card {

    List<Coordinate> possibleTargets(Coordinate playerPosition);

}
