package org.model.model.player.strategy;

import org.model.board.Coordinate;
import org.model.board.InactiveRockSpawner;
import org.model.cards.Card;
import org.model.cards.ForwardOne;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.ForwardMove;
import org.model.player.strategy.MatchSimulation;

import java.util.List;

public class SimulationSzenario {

    private MatchSimulation matchSimulation;
    private int playerId = 10000;

    public SimulationSzenario(int playerCount, Card...cardSelection) {
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(createMatch(playerCount, cardSelection));
    }

    public SimulationSzenario withShipAt(Coordinate coordinate) {
        if(coordinateIsOccupied(coordinate)) {
            throw new IllegalArgumentException("The coordinate: " + coordinate + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(coordinate, new Ship(playerId++));
        return this;
    }

    public SimulationSzenario withShipCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate shipPos = new Coordinate(playerPos.lane() + relativeLane, playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(shipPos)) {
            throw new IllegalArgumentException("The coordinate: " + shipPos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(shipPos, new Ship(playerId++));
        return this;
    }

    public SimulationSzenario withMineCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate minePos = new Coordinate(playerPos.lane() + relativeLane, playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(minePos)) {
            throw new IllegalArgumentException("The coordinate: " + minePos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(minePos, new Mine());
        return this;
    }

    public SimulationSzenario withMineAt(Coordinate coordinate)
    {
        if(coordinateIsOccupied(coordinate)) {
            throw new IllegalArgumentException("The coordinate: " + coordinate + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(coordinate, new Mine());
        return this;
    }

    public SimulationSzenario withRockAt(Coordinate coordinate)
    {
        if(coordinateIsOccupied(coordinate)) {
            throw new IllegalArgumentException("The coordinate: " + coordinate + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(coordinate, new Rock());
        return this;
    }

    public SimulationSzenario withRockCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate rockPos = new Coordinate(playerPos.lane() + relativeLane, playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(rockPos)) {
            throw new IllegalArgumentException("The coordinate: " + rockPos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(rockPos, new Rock());
        return this;
    }

    public SimulationSzenario forwardCurrentPlayer()
    {
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(1));
        return this;
    }

    public SimulationSzenario draw(int howMany)
    {
        matchSimulation
                .getSimulation()
                .findPlayerInActives(matchSimulation.getSimulation().getCurrentPlayer())
                .getLoadout()
                .drawCards(howMany);
        return this;
    }


    public MatchSimulation build() {
        return matchSimulation;
    }


    private Match createMatch(int playerCount, Card... cards)
    {
        return new Setup()
                .withBoard(5,8)
                .withPlayers(playerCount)
                .withCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build()
                .getMatch();
    }

    private boolean coordinateIsOccupied(Coordinate coordinate) {
        return matchSimulation.getBoard().boardLayout().get(coordinate) != null;
    }




    // random game state + show + showtree

}
