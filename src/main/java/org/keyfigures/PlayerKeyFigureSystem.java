package org.keyfigures;

import org.botconfig.BotConfigElement;
import org.botconfig.BotConfigLoader;
import org.controller.MatchController;
import org.model.board.BalancedRockSpawner;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.StatHolder;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.util.StopwatchUtils;

import java.time.Duration;
import java.util.*;

import static org.keyfigures.PlayerKeyFigure.*;

public class PlayerKeyFigureSystem
{
    int iterations;
    List<ComputerPlayer> selectedComputerPlayers;
    CSVCreator csv;

    /// # Folgende Bots existieren:
    /// - Closed: Navi Pirat
    /// - TurnBased: Mal-so-mal-so Zwei Drittel Terror
    /// - Vicinity/Card: Leuchtturm Tunnelblick Stratege
    /// - WaitForOpportunity: KomBo
    /// - PhaseDriven: Spätzünder Spielverderber Zweistein

    public PlayerKeyFigureSystem(int iterations, List<ComputerPlayer> cpuPlayers)
    {
        this.iterations = iterations;
        this.selectedComputerPlayers = cpuPlayers;
        csv = new CSVCreator();
    }

    public static void main(String[] args)
    {
        //List<ComputerPlayer> cpuPlayers
        // = selectCPUPlayersOnlyIncludes(List.of("Navi", "Spätzünder",
        // "Stratege", "Zwei Drittel Terror"));
        List<ComputerPlayer> cpuPlayers
            = selectCPUPlayersWithExclusion(List.of("KomBo", "Zweistein"));
        //List<ComputerPlayer> cpuPlayers = selectAllClosedBots();
        //List<ComputerPlayer> cpuPlayers = selectAllPossibleAdaptiveBots();
        //List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
        PlayerKeyFigureSystem keyFigureSystem = new PlayerKeyFigureSystem(3, cpuPlayers);
        keyFigureSystem.runSimulations();
    }

    private void runSimulations()
    {
        int currentIteration = 1;
        createCSVFile();
        while (currentIteration <= iterations)
        {
            logHeader(currentIteration);

            MatchController controller = setupMatchAndController();
            controller.startMatch();

            StopwatchUtils.TimedResult<Void> tr
                = StopwatchUtils.time(() -> waitForGameOver(controller));

            int remainingIterations = iterations - currentIteration;
            logRuntime(tr.millis(), remainingIterations);

            BoardStatistics statistics = controller.boardStatistics().orElseThrow();
            extractStatisticsAndWriteCSV(statistics, currentIteration);

            logCSV(currentIteration);

            currentIteration++;
        }

        csv.closeWriter();
        System.out.println(" KeyFigureSystem > Finished " + iterations + " iterations");
        System.out.println("-------------------------------------------------");

        System.exit(0);
    }

    private String formattedRemainingTime(long  iterationRuntimeMs, int remainingIterations)
    {
        Duration duration = Duration.ofMillis(iterationRuntimeMs * remainingIterations);
        long hh = duration.toHours();
        long mm = duration.toMinutesPart();
        long ss = duration.toSecondsPart();
        long ms = duration.toMillisPart();
        return String.format("%02dH:%02dM:%02dS:%02dMS", hh, mm, ss, ms);
    }

    private String formattedRuntime(long  iterationRuntimeMs)
    {
        Duration duration = Duration.ofMillis(iterationRuntimeMs);
        long hh = duration.toHours();
        long mm = duration.toMinutesPart();
        long ss = duration.toSecondsPart();
        long ms = duration.toMillisPart();
        return String.format("%02dH:%02dM:%02dS:%02dMS", hh, mm, ss, ms);
    }

    private void waitForGameOver(MatchController controller)
    {
        while (!controller.isGameOver())
        {
            Thread.onSpinWait();
        }
    }


    private void createCSVFile()
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" KeyFigureSystem");
        System.out.println("-------------------------------------------------");
        System.out.println(" > Creating CSV file");
        String[] keys = PlayerKeyFigure.stringValues();
        csv.createCSVFile(keys);
        System.out.println(" > CSV file has been created!");
    }


    private void extractStatisticsAndWriteCSV(BoardStatistics statistics, int currentIteration)
    {
        int numberPlayers = selectedComputerPlayers.size();
        int numberKeys = PlayerKeyFigure.values().length;
        String[][] values = new String[numberPlayers][numberKeys];

        int currStatisticIndex = 0;
        for(int id : statistics.playerStats().keySet())
        {
            StatHolder holder = statistics.playerStats().get(id);
            String[] playerKeyFigures = new String[numberKeys];

            String playerName = statistics.findPlayerName(id);
            playerKeyFigures[NAME.ordinal()] = playerName;
            playerKeyFigures[ITERATION.ordinal()] = currentIteration + "";
            playerKeyFigures[PLACE.ordinal()] = holder.place() + "";
            playerKeyFigures[AVG_PLACE.ordinal()] = holder.averagePlaceDuringMatch() + "";
            playerKeyFigures[AVG_PLACE_IN_ACTIVES.ordinal()] = holder.averagePlaceInActives() + "";
            playerKeyFigures[TIMES_PLAYER_LEAD.ordinal()] = holder.amountOfLeadingPositions() + "";
            playerKeyFigures[MEAN_PROCESSING_TIME.ordinal()] = holder.meanProcessingTime() + "";
            playerKeyFigures[MEDIAN_PROCESSING_TIME.ordinal()] = holder.medianProcessingTime() + "";
            playerKeyFigures[Q3_PROCESSING_TIME.ordinal()] = holder.q3ProcessingTime() + "";
            playerKeyFigures[PATH_WALKED.ordinal()] = holder.pathWalked() + "";
            playerKeyFigures[TURNS_PLAYED.ordinal()] = holder.turnsPlayed() + "";
            playerKeyFigures[INACTIVE_TURNS.ordinal()] = holder.inactiveTurns() + "";
            playerKeyFigures[FORWARD_MOVEMENTS.ordinal()] = holder.forwardMovements() + "";
            playerKeyFigures[SIDEWAYS_MOVEMENTS.ordinal()] = holder.sidewaysMovements() + "";
            playerKeyFigures[BACKWARDS_MOVEMENTS.ordinal()] = holder.backwardsMovements() + "";
            playerKeyFigures[HITS_ON_SHIPS.ordinal()] = holder.hitsOnShips() + "";
            playerKeyFigures[TARGETED_BY_SHIPS.ordinal()] = holder.targetedByShips() + "";
            playerKeyFigures[CLEAR_MINES.ordinal()] = holder.clearMines() + "";
            playerKeyFigures[DESTROYED_MINES.ordinal()] = holder.destroyedMines() + "";
            playerKeyFigures[DESTROYED_ROCKS.ordinal()] = holder.destroyedRocks() + "";
            playerKeyFigures[DAMAGE_MINES.ordinal()] = holder.damageMines() + "";
            playerKeyFigures[MINE_COLLISIONS.ordinal()] = holder.mineCollisions() + "";
            playerKeyFigures[ROCK_COLLISIONS.ordinal()] = holder.rockCollisions() + "";
            addMoveCounts(playerKeyFigures, holder);
            values[currStatisticIndex] = playerKeyFigures;
            currStatisticIndex++;
        }
        csv.writeLineByLine(values, false, false);
    }

    private void addMoveCounts(String[] playerKeyFigures, StatHolder holder)
    {
        playerKeyFigures[LAY_MINES_MOVES.ordinal()] = holder.movesPlayed()
            .get(LayMinesMove.class.getSimpleName()) + "";
        playerKeyFigures[FORWARD_MOVES.ordinal()] = holder.movesPlayed()
            .get(ForwardMove.class.getSimpleName()) + "";
        playerKeyFigures[BROADSIDE_MOVES.ordinal()] = holder.movesPlayed()
            .get(BroadsideMove.class.getSimpleName()) + "";
        playerKeyFigures[RAM_MOVES.ordinal()] = holder.movesPlayed()
            .get(RamMove.class.getSimpleName()) + "";
        playerKeyFigures[MANEUVER_MOVES.ordinal()] = holder.movesPlayed()
            .get(ManeuverMove.class.getSimpleName()) + "";
        playerKeyFigures[STEER_MOVES.ordinal()] = holder.movesPlayed()
            .get(SteerMove.class.getSimpleName()) + "";
        playerKeyFigures[HOOK_MOVES.ordinal()] = holder.movesPlayed()
            .get(HookMove.class.getSimpleName()) + "";
    }


    private MatchController setupMatchAndController()
    {
        Match match = new Setup()
            .withComputerPlayers(selectedComputerPlayers)
            .withRockSpawner(new BalancedRockSpawner())
            .withBoard(11, 18)
            .build();
        return new MatchController(match, 0);
    }

    private static List<ComputerPlayer> selectCPUPlayersWithExclusion(List<String> excludedNames)
    {
        List<ComputerPlayer> cpuPlayers = new ArrayList<>();
        BotConfigLoader config = new BotConfigLoader();
        for (BotConfigElement bot : config.elements())
        {
            if(!excludedNames.contains(bot.displayName()))
            {
                ComputerPlayer cpu = bot.createComputerPlayer();
                cpuPlayers.add(cpu);
            }
        }
        return cpuPlayers;
    }

    private static List<ComputerPlayer> selectCPUPlayersOnlyIncludes(List<String> includedNames)
    {
        List<ComputerPlayer> cpuPlayers = new ArrayList<>();
        BotConfigLoader config = new BotConfigLoader();
        for (BotConfigElement bot : config.elements())
        {
            if(includedNames.contains(bot.displayName()))
            {
                ComputerPlayer cpu = bot.createComputerPlayer();
                cpuPlayers.add(cpu);
            }
        }
        return cpuPlayers;
    }



    private static List<ComputerPlayer> selectAllCPUPlayers()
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

    private static List<ComputerPlayer> selectAllClosedBots()
    {
        List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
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

    private static List<ComputerPlayer> selectAllPAdaptiveBots()
    {
        List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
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

    private void logHeader(int currentIteration)
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" KeyFigureSystem");
        System.out.println("-------------------------------------------------");
        System.out.printf(" > Playing Game:              %d / %d%n", currentIteration, iterations);
    }

    private void logRuntime(long runtimeMs, int remainingIterations)
    {
        System.out.printf(" > Runtime:                   %s%n", formattedRuntime(runtimeMs));
        System.out.printf(" > Estimated remaining time:  %s%n",
            formattedRemainingTime(runtimeMs, remainingIterations));
    }

    private void logCSV(int currentIteration)
    {
        System.out.printf(" > Writing CSV records for:   Iteration %d%n", currentIteration);
        System.out.println("-------------------------------------------------");
    }

}
