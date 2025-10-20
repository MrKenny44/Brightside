package org.simulation;

import org.controller.MatchController;
import org.model.board.BalancedRockSpawner;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.OngoingBoardStatistics;
import org.model.board.stats.PlayerStatistics;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.ComputerPlayer;
import org.model.player.Player;
import org.online.MatchProxy;
import org.saveload.DummyPersistence;
import org.time.Stopwatch;

import java.time.Duration;
import java.util.*;

import static org.simulation.SimulationStatistic.*;

public class ComputerPlayerSimulation
{
    private final int iterations;
    private final List<ComputerPlayer> selectedComputerPlayers;
    private final CSVWriter csv;

    public ComputerPlayerSimulation(int iterations, List<ComputerPlayer> cpuPlayers)
    {
        this.iterations = iterations;
        this.selectedComputerPlayers = cpuPlayers;
        csv = new CSVWriter();
    }

    public static void main(String[] args)
    {
        SimulationSetup decoder = new SimulationSetup();
        decoder.start();
        int iterations = decoder.iterations;
        List<ComputerPlayer> cpuPlayers = decoder.selectedCPUPlayers;

        ComputerPlayerSimulation
			computerPlayerSimulation = new ComputerPlayerSimulation(iterations, cpuPlayers);
        computerPlayerSimulation.runSimulations();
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

            Stopwatch.TimedResult<Void> tr
                = Stopwatch.time(() -> waitForGameOver(controller));

            int remainingIterations = iterations - currentIteration;
            logRuntime(tr.millis(), remainingIterations);

            BoardStatistics statistics = controller.boardStatistics().orElseThrow();
            extractStatisticsAndWriteCSV(statistics, currentIteration);

            logCSV(currentIteration);

            currentIteration++;
        }

        csv.closeWriter();
        System.out.println(" ComputerPlayerSimulation > Finished " + iterations + " iterations");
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
        while (!controller.isMatchOver())
        {
            Thread.onSpinWait();
        }
    }

    private void createCSVFile()
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" ComputerPlayerSimulation");
        System.out.println("-------------------------------------------------");
        System.out.println(" > Creating CSV file");
        String[] keys = SimulationStatistic.stringValues();
        csv.createCSVFile(keys);
        System.out.println(" > CSV file has been created!");
    }


    private void extractStatisticsAndWriteCSV(BoardStatistics statistics, int currentIteration)
    {
        int numberPlayers = selectedComputerPlayers.size();
        int numberKeys = SimulationStatistic.values().length;
        String[][] values = new String[numberPlayers][numberKeys];

        int currStatisticIndex = 0;
        for(Player player : statistics.players())
        {
            PlayerStatistics holder = statistics.playerStats(player.getPlayerID());
            String[] playerKeyFigures = new String[numberKeys];

            String playerName = statistics.findPlayerName(player.getPlayerID());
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

    private void addMoveCounts(String[] playerKeyFigures, PlayerStatistics holder)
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
        MatchProxy matchProxy = new Setup()
            .withComputerPlayers(selectedComputerPlayers)
            .withRockSpawner(new BalancedRockSpawner())
            .withBoard(11, 18)
            .build();
        return new MatchController(matchProxy, new DummyPersistence(), 0);
    }

    private void logHeader(int currentIteration)
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" ComputerPlayerSimulation");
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
