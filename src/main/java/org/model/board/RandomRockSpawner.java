package org.model.board;


import java.util.Random;
import java.util.random.RandomGenerator;

/**
 * Diese Klasse ist Teil des Strategy Patterns: Sie repräsentiert eine konkrete Strategie, ein Feld zum Respawnen
 * eines Felsens auszuwählen. Das gewählte Feld muss vor oder auf der Höhe des hintersten Spielers liegen.
 */
public class RandomRockSpawner implements RockSpawner
{
    public transient RandomGenerator random;

    //GSON uses the default constructor, so the transient random generator has to be instantiated here.
    public RandomRockSpawner()
    {
        this.random = new Random();
    }

    public Board spawnRock(Board board)
    {
        return spawnRockAhead(board, lowestProgress(board), random);
    }
}
