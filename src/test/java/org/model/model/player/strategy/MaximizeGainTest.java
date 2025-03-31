package org.model.model.player.strategy;

import org.GUI.match.SouthPanel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.Card;
import org.model.cards.ForwardOne;
import org.model.cards.ForwardTwo;
import org.model.cards.LayMines;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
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

    @Test
    void forward_with_collision_that_ends_on_mine_is_evaluated_negative_and_takes_cost_of_card_into_account()
    {
        Match match1 = createMatch(new ForwardTwo(),new ForwardTwo(), new LayMines());
        this.matchSimulation.createSimulation(match1);
        placeMines();
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        MatchSimulation previousSim1 = new MatchSimulation();
        previousSim1.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int lowCost = maximizeGain.calculateScore(new ForwardMove(2), previousSim1, matchSimulation);
        System.out.println("L" + lowCost);


        Match match2 = createMatch(new ForwardTwo(),new ForwardOne(), new ForwardTwo(), new LayMines());
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match2);
        matchSimulation.getSimulation()
                .findPlayerInActives(matchSimulation.getSimulation().getCurrentPlayer())
                .getLoadout()
                .drawCards(1);
        placeMines();
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        MatchSimulation previousSim2 = new MatchSimulation();
        previousSim2.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int highCost = maximizeGain.calculateScore(new ForwardMove(2), previousSim2, matchSimulation);
        System.out.println("H" + highCost);
        assertTrue(highCost < lowCost);
    }

    @Test
    void forward_with_collision_on_ship_is_punished_according_to_cost_of_card()
    {
        Match match1 = createMatch(new ForwardOne(),new ForwardTwo(), new LayMines());
        this.matchSimulation.createSimulation(match1);
        placeShip();
        MatchSimulation previousSim1 = new MatchSimulation();
        previousSim1.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        int a = maximizeGain.calculateScore(new ForwardMove(1), previousSim1, matchSimulation);
        System.out.println("L" + a);

        Match match2 = createMatch(new ForwardTwo(), new ForwardTwo(), new LayMines());
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match2);
        placeShip();
        MatchSimulation previousSim2 = new MatchSimulation();
        previousSim2.createSimulation(matchSimulation.getSimulation());
        matchSimulation.executeMove(new ForwardTwo(), new ForwardMove(2));
        int b = maximizeGain.calculateScore(new ForwardMove(2), previousSim2, matchSimulation);
        System.out.println("H" + b);
        assertTrue(b < a);
    }

















    private Match createMatch(Card... cards) {
        return new Setup()
                .withPlayers(2)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

    private void placeShip()
    {
        Coordinate playerPos = matchSimulation.getSimulation().getCurrentPlayerPosition();
        Coordinate ship = new Coordinate(playerPos.lane(), playerPos.progress()+1);
        matchSimulation.getSimulation().getBoard().placeEntity(ship, new Ship(10));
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
