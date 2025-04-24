package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.Player;
import org.model.player.strategy.MaximizeGain;
import org.observer.MatchObserver;

import java.util.ArrayList;
import java.util.List;

public class ConsoleUI implements MatchObserver {

    MatchController controller;

    public ConsoleUI() {
        List<ComputerPlayer> players = new ArrayList<>();
        ComputerPlayer player1 = new ClosedBot(1, new MaximizeGain());
        players.add(player1);
        ComputerPlayer player2 = new ClosedBot(2, new MaximizeGain());
        players.add(player2);
        ComputerPlayer player3 = new ClosedBot(3, new MaximizeGain());
        players.add(player3);
        ComputerPlayer player4 = new ClosedBot(4, new MaximizeGain());
        players.add(player4);
        ComputerPlayer player5 = new ClosedBot(5, new MaximizeGain());
        players.add(player5);
        ComputerPlayer player6 = new ClosedBot(6, new MaximizeGain());
        players.add(player6);
        ComputerPlayer player7 = new ClosedBot(7, new MaximizeGain());
        players.add(player7);
        controller = new Setup()
                .withComputerPlayers(players)
                .withBoard(10,15)
                .withRockSpawner(new MeanRockSpawner())
                .build();
        controller.addObserver(this);
        controller.start();
    }

    public static void main(String[] args) {
        System.out.println("Game started");
        ConsoleUI ui = new ConsoleUI();
        System.out.println("Game ended");
        System.out.println("Transkript: ");
        System.out.println(ui.controller.getTranscript());
    }

    @Override
    public void update()
    {
        System.out.println("BOARD UPDATE");

        for (int i = controller.getMatch().board().maxProgress(); i >= 1; i--)
        {
            for (int j = 1; j <= controller.getMatch().board().maxLane(); j++)
            {
                Coordinate c = new Coordinate(j, i);
                if(controller.board().containsKey(c))
                {
                    Entity e = controller.board().get(c);
                    switch(e)
                    {
                        case Ship _:
                            System.out.print("S" + ((Ship) e).playerID() + " ");
                            break;
                        case Rock _:
                            System.out.print("R  ");
                            break;
                        case Mine _:
                            System.out.print("M  ");
                            break;
                        default:
                            throw new IllegalStateException("Unexpected value: " + e);
                    }
                }
                else
                {
                    System.out.print("-  ");
                }
            }
            System.out.println();
        }
        System.out.println(currentHandAsString());
    }


    private String currentHandAsString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Player ").append(controller.currentPlayer().getPlayerID()).append("\n");
        for(Card c : controller.currentHand())
        {
            sb.append(c.getClass().getSimpleName()).append(" ");
        }
        return sb.toString();
    }

}
