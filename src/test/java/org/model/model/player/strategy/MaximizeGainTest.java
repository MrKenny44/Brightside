package org.model.model.player.strategy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.Card;
import org.model.cards.ForwardOne;
import org.model.cards.ForwardTwo;
import org.model.cards.LayMines;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.moves.LayMinesMove;
import org.model.moves.Move;
import org.model.moves.MoveFactory;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.MaximizeGain;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MaximizeGainTest {

    MaximizeGain maximizeGain;
    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp() {
        this.maximizeGain = new MaximizeGain();
        this.matchSimulation = new MatchSimulation();
    }

    @Test
    void forward_without_collision_is_evaluated_as_positive_behavior()
    {
        Match match = createMatch(new ForwardOne(), new ForwardTwo());
        MatchSimulation previousSim = new MatchSimulation();
        previousSim.createSimulation(match);
        this.matchSimulation.createSimulation(match);
        Move fwdOne = new ForwardMove(1);
        matchSimulation.executeMove(new ForwardOne(), fwdOne);
        assertTrue(maximizeGain.calculateScore(fwdOne, previousSim, matchSimulation) > 0);
    }

    @Test
    void forward_with_collision_is_evaluated_as_negative_behavior()
    {
        Match match = createMatch(new ForwardTwo(),new ForwardTwo(), new LayMines());
        this.matchSimulation.createSimulation(match);
        placeMines();
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        MatchSimulation previousSim = new MatchSimulation();
        previousSim.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        assertTrue(maximizeGain.calculateScore(new ForwardMove(1), previousSim, matchSimulation) < 0);
    }

    private Match createMatch(Card... cards) {
        return new Setup()
                .withPlayers(2)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

    private void placeMines() {
        Coordinate playerPos = matchSimulation.getSimulation().getCurrentPlayerPosition();
        Move mines = new MoveFactory().produceMove(new LayMines(),
                new Coordinate[]{
                        new Coordinate(playerPos.lane(), playerPos.progress() + 4),
                        new Coordinate(playerPos.lane() + 1, playerPos.progress() + 4)
                });
        matchSimulation.executeMove(new LayMines(), mines);
    }

}
