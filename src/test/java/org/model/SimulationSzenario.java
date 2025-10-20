package org.model;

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
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.match.MatchSimulation;
import org.model.player.strategy.MaximizeGain;
import org.online.MatchProxy;

import java.util.ArrayList;
import java.util.List;

public class SimulationSzenario
{

    private final MatchSimulation matchSimulation;
    private int playerId = 10000;

    public SimulationSzenario(int playerCount, Card... startingLoadout)
    {
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(createMatch(playerCount, startingLoadout).match());
    }

    public SimulationSzenario(int playerCount,
                               int cpuPlayersCount,
                               Card... startingLoadout)
    {
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(createMatchWithStartingCPU(playerCount,
                createCPUPlayers(cpuPlayersCount), startingLoadout).match());
    }

    private List<ComputerPlayer> createCPUPlayers(int amount)
    {
        List<ComputerPlayer> players = new ArrayList<>();
        for(int i = 0; i < amount; i++)
        {
            ComputerPlayer p = new ClosedBot(new MaximizeGain());
            players.add(p);
        }
        return players;
    }

    public SimulationSzenario withShipCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate shipPos = new Coordinate(playerPos.lane() + relativeLane,
                playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(shipPos))
        {
            throw new IllegalArgumentException("The coordinate: " + shipPos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(shipPos, new Ship(playerId++));
        return this;
    }

    public SimulationSzenario withMineCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate minePos = new Coordinate(playerPos.lane() + relativeLane,
                playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(minePos))
        {
            throw new IllegalArgumentException("The coordinate: " + minePos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(minePos, new Mine(-1));
        return this;
    }

    public SimulationSzenario withRockCloseBy(int relativeLane, int relativeProgress)
    {
        Coordinate playerPos = matchSimulation.getCurrentPlayerPosition();
        Coordinate rockPos = new Coordinate(playerPos.lane() + relativeLane,
                playerPos.progress() + relativeProgress);
        if(coordinateIsOccupied(rockPos))
        {
            throw new IllegalArgumentException("The coordinate: " + rockPos + " is occupied");
        }
        matchSimulation.getBoard().placeEntity(rockPos, new Rock());
        return this;
    }

    public SimulationSzenario forwardCurrentPlayer(int howMany)
    {
        matchSimulation.executeMove(new ForwardOne(), new ForwardMove(howMany));
        return this;
    }


    public SimulationSzenario draw(int howMany)
    {
        matchSimulation
                .getSimulation()
                .activePlayerByID(matchSimulation.getSimulation().currentTurn())
                .loadout()
                .drawCards(howMany);
        return this;
    }


    public MatchSimulation build()
    {
        return matchSimulation;
    }


    private MatchProxy createMatch(int playerCount, Card... cards)
    {
        return new Setup()
                .withBoard(Setup.MINIMUM_BOARD_LANE,Setup.MINIMUM_BOARD_PROGRESS)
                .withHumanPlayers(playerCount)
                .withStartingCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build();
    }

    private MatchProxy createMatchWithStartingCPU(int playerCount,
                                             List<ComputerPlayer> computerPlayers,
                                             Card... cards)
    {
        return new Setup()
                .withBoard(Setup.MINIMUM_BOARD_LANE,Setup.MINIMUM_BOARD_PROGRESS)
                .withHumanPlayers(playerCount)
                .withComputerPlayers(computerPlayers)
                .withStartingPlayer(computerPlayers.getFirst())
                .withStartingCards(List.of(cards))
                .withRockSpawner(new InactiveRockSpawner())
                .build();
    }

    private boolean coordinateIsOccupied(Coordinate coordinate)
    {
        return matchSimulation.getBoard().boardLayout().get(coordinate) != null;
    }

}
