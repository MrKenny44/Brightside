package org.keyfigures;

import org.botconfig.BotConfigElement;
import org.botconfig.BotConfigLoader;
import org.controller.MatchController;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.StatHolder;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlayerKeyFigureSystem
{
    int iterations;
    List<ComputerPlayer> selectedComputerPlayers;

    Map<String, KeyFigureHolder> accumulatedStatistics;

    public PlayerKeyFigureSystem(int iterations, List<ComputerPlayer> cpuPlayers)
    {
        this.iterations = iterations;
        this.accumulatedStatistics = new HashMap<>();
        for (ComputerPlayer cpuPlayer : cpuPlayers)
        {
            if(nameIsPresentAsKey(cpuPlayer.name()))
            {
                accumulatedStatistics
                    .get(cpuPlayer.name())
                    .incrementNumberOfBotsWithSameStrategy(1);
            }
            else
            {
                KeyFigureHolder holder = new KeyFigureHolder();
                this.accumulatedStatistics.put(cpuPlayer.name(), holder);
            }

        }
        this.selectedComputerPlayers = cpuPlayers;
    }

    private boolean nameIsPresentAsKey(String name)
    {
        return accumulatedStatistics.containsKey(name);
    }

    public static void main(String[] args)
    {

        //List<ComputerPlayer> cpuPlayers = selectAllPossibleClosedBots();
        //cpuPlayers.addAll(selectAllPossibleClosedBots());
        List<ComputerPlayer> cpuPlayers = selectAllPossibleCPUPlayers();
        PlayerKeyFigureSystem test = new PlayerKeyFigureSystem(3, cpuPlayers);
        test.runSimulations();
        //Thread.getAllStackTraces().keySet().forEach(System.out::println);
    }

    public void runSimulations()
    {
        int currentIteration = 1;
        while(currentIteration <= iterations)
        {
            System.out.println("KeyFigureSystem: \tPlaying Game Nr " + currentIteration);

            MatchController controller = setupMatchAndController();
            startController(controller);
            while (!controller.isGameOver())
            {
                Thread.onSpinWait();
            }
            BoardStatistics statistics = controller.getMatch().boardStatistics();
            extractStatistics(statistics);

            currentIteration++;
        }
        System.out.println("KeyFigureSystem: \tFinished  " + iterations + " iterations");
        computeKeyFigures();
        for(Map.Entry<String, KeyFigureHolder> playerNameToStats : accumulatedStatistics.entrySet())
        {
            System.out.printf(
                "%s\t%s%n",
                playerNameToStats.getKey(),
                playerNameToStats.getValue().keyFigures);
        }
        System.out.println("KeyFigureSystem: \tFinished creating key figures");
        createCSVFile();
        System.out.println("KeyFigureSystem: \tCSV-file created");

    }

    public void computeKeyFigures()
    {
        for(KeyFigureHolder holder : accumulatedStatistics.values())
        {
            holder.createKeyFigures();
        }
    }

    public void createCSVFile()
    {
        System.out.println("Creating CSV file");
    }

    private void extractStatistics(BoardStatistics statistics)
    {
        for(int id : statistics.playerStats().keySet())
        {
            StatHolder holder = statistics.playerStats().get(id);
            String playerName = statistics.findPlayerName(id);
            accumulatedStatistics.get(playerName).passKeyFigures(holder);
        }
    }

    private MatchController setupMatchAndController()
    {
        Match match = new Setup()
                .withComputerPlayers(selectedComputerPlayers)
                .withBoard(11, 18)
                .build();
        MatchController controller = new MatchController(match);
        controller.setProcessingDelay(1);
        return controller;
    }

    private void startController(MatchController controller)
    {
        controller.checkAndHandleNextPlayer();
    }


    private static List<ComputerPlayer> selectAllPossibleCPUPlayers()
    {
        List<ComputerPlayer> cpuPlayers = new ArrayList<>();
        BotConfigLoader config = new BotConfigLoader();
        for (BotConfigElement bot : config.elements())
        {
            ComputerPlayer cpu = bot.createComputerPlayer();
            cpuPlayers.add(cpu);
        }
        return cpuPlayers;
    }

    private static List<ComputerPlayer> selectAllPossibleClosedBots()
    {
        List<ComputerPlayer> cpuPlayers = selectAllPossibleCPUPlayers();
        List<ComputerPlayer> selected = new ArrayList<>();
        for (ComputerPlayer bot : cpuPlayers)
        {
            if (bot instanceof ClosedBot)
            {
                selected.add(bot);
            }
        }
        return selected;
    }

    private static List<ComputerPlayer> selectAllPossibleAdaptiveBots()
    {
        List<ComputerPlayer> cpuPlayers = selectAllPossibleCPUPlayers();
        List<ComputerPlayer> selected = new ArrayList<>();
        for (ComputerPlayer bot : cpuPlayers)
        {
            if (bot instanceof AdaptiveBot)
            {
                selected.add(bot);
            }
        }
        return selected;
    }


}
