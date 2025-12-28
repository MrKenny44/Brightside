package org.simulation;

import org.controller.MatchController;
import org.model.board.BalancedRockSpawner;
import org.model.board.stats.BoardStatistics;
import org.model.board.stats.TurnStatistics;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.moves.*;
import org.model.player.ComputerPlayer;
import org.model.player.Player;
import org.saveload.DummyPersistence;
import org.time.Stopwatch;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

import static org.simulation.SimulationStatistic.*;

public class ComputerPlayerSimulation
{
	public static final String LONG_LINE = "-------------------------------------------------";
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
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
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

            BoardStatistics statistics = controller.boardStatistics();
            extractStatisticsAndWriteCSV(statistics, currentIteration);

            logCSV(currentIteration);

            currentIteration++;
        }

        csv.closeWriter();
        System.out.println(" ComputerPlayerSimulation > Finished " + iterations + " iterations");
        System.out.println(LONG_LINE);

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
            controller.refreshBots();
            Thread.onSpinWait();
        }
    }

    private void createCSVFile()
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" ComputerPlayerSimulation");
        System.out.println(LONG_LINE);
        System.out.println(" > Creating CSV file");
        String[] keys = SimulationStatistic.stringValues();
        csv.createCSVFile(keys);
        System.out.println(" > CSV file has been created!");
    }


    private void extractStatisticsAndWriteCSV(BoardStatistics statistics, int currentIteration)
    {
        int numberRows = calculateNumberOfRows(statistics);
        int numberKeys = SimulationStatistic.values().length;
        String[][] values = new String[numberRows][numberKeys];

        int currRowIdx = 0;
        for(Player player : selectedComputerPlayers)
        {
            List<TurnStatistics> statList = statistics.statisticsList(player.getPlayerID());
            for(TurnStatistics stats : statList)
            {
                String[] statisticRow = new String[numberKeys];
                statisticRow[NAME.ordinal()] = player.name();
                statisticRow[ITERATION.ordinal()] = currentIteration + "";
                statisticRow[TURNS_PLAYED.ordinal()] = statList.size() + "";
                setSingleValues(statisticRow, stats);
                setListValues(statisticRow, stats);
                values[currRowIdx] = statisticRow;
                currRowIdx++;
            }
        }
        csv.writeLineByLine(values, false, false);
    }

    private void setSingleValues(String[] statisticRow, TurnStatistics stats)
    {
        statisticRow[EXPECTED_NUM_MOVES_PLAYED.ordinal()]
            = stats.expectedNumberOfMovesPlayed() + "";
        statisticRow[HAND_SIZE.ordinal()] = stats.handSize() + "";
        statisticRow[RISK_LEVEL.ordinal()] = stats.riskLevel() + "";
        statisticRow[FWD_MOVEMENTS.ordinal()] = stats.forwardMovements() + "";
        statisticRow[BWD_MOVEMENTS.ordinal()] = stats.backwardsMovements() + "";
        statisticRow[SWD_MOVEMENTS.ordinal()] = stats.sidewaysMovements() + "";
        statisticRow[PATH_WALKED.ordinal()] = stats.pathWalked() + "";
        statisticRow[HITS_ON_SHIPS.ordinal()] = stats.hitsOnShips() + "";
        statisticRow[ACTIVE_MINES_ON_SHIPS.ordinal()] = stats.activeMineOnShip() + "";
        statisticRow[ACTIVE_MINES_ON_ROCKS.ordinal()] = stats.activeMineOnRock() + "";
        statisticRow[ACTIVE_MINES_ON_MINES.ordinal()] = stats.activeMineOnMine() + "";
        statisticRow[ACTIVE_MINE_COLLISIONS.ordinal()] = stats.activeMineCollisions() + "";
        statisticRow[ACTIVE_ROCK_COLLISIONS.ordinal()] = stats.activeRockCollisions() + "";
        statisticRow[TARGETED_BY_SHIPS.ordinal()] = stats.targetedByShips() + "";
        statisticRow[PASSIVE_MINE_COLLISIONS.ordinal()] = stats.passiveMineCollisions() +"";
        statisticRow[PASSIVE_ROCK_COLLISIONS.ordinal()] = stats.passiveRockCollisions() +"";
        statisticRow[PASSIVE_MINES_ON_SHIPS.ordinal()] = stats.passiveMineOnShip() + "";
        statisticRow[PASSIVE_MINES_ON_ROCKS.ordinal()] = stats.passiveMineOnRock() + "";
        statisticRow[PLACE_AT_END_OF_TURN.ordinal()] = stats.placeAtEndOfTurn() + "";
        statisticRow[PLACE_AT_END_OF_TURN_IN_ACTIVES.ordinal()]
            = stats.placeAtEndOfTurnInActives() + "";
        statisticRow[SCORE.ordinal()] = stats.score() + "";
        statisticRow[PROCESSING_TIME.ordinal()] = stats.processingTime() + "";
        statisticRow[INACTIVE_TURNS.ordinal()] = stats.inactiveTurn() + "";
        statisticRow[LEADING_TURNS.ordinal()] = stats.leadingTurns() + "";
        statisticRow[LEADING_ROUNDS.ordinal()] = stats.leadingRounds() + "";
        statisticRow[FINAL_PLACE.ordinal()] = stats.finalPlace() + "";
        addMoveCounts(statisticRow, stats);
    }

    private void addMoveCounts(String[] statisticRow, TurnStatistics stats)
    {
        statisticRow[LAY_MINES_MOVES.ordinal()] = stats.movesPlayed()
            .get(LayMinesMove.class.getSimpleName()) + "";
        statisticRow[FORWARD_MOVES.ordinal()] = stats.movesPlayed()
            .get(ForwardMove.class.getSimpleName()) + "";
        statisticRow[BROADSIDE_MOVES.ordinal()] = stats.movesPlayed()
            .get(BroadsideMove.class.getSimpleName()) + "";
        statisticRow[RAM_MOVES.ordinal()] = stats.movesPlayed()
            .get(RamMove.class.getSimpleName()) + "";
        statisticRow[MANEUVER_MOVES.ordinal()] = stats.movesPlayed()
            .get(ManeuverMove.class.getSimpleName()) + "";
        statisticRow[STEER_MOVES.ordinal()] = stats.movesPlayed()
            .get(SteerMove.class.getSimpleName()) + "";
        statisticRow[HOOK_MOVES.ordinal()] = stats.movesPlayed()
            .get(HookMove.class.getSimpleName()) + "";
    }

    private void setListValues(String[] statisticRow, TurnStatistics stats)
    {
        statisticRow[CARD_SEQUENCE.ordinal()] = stats.cardSequence().toString();
        statisticRow[POSITIONS.ordinal()] = stats.positions().toString();
        statisticRow[HIT_SEQUENCE.ordinal()] = stats.hitSequence().toString();
        //statisticRow[EXPECTED_POSITION_AFTER_TURN.ordinal()]
        //    = stats.expectedPositionAfterTurn().toString();
    }

    private int calculateNumberOfRows(BoardStatistics statistics)
    {
        int rows = 0;
        for(Player player : selectedComputerPlayers)
        {
            rows += statistics.statisticsList(player.getPlayerID()).size();
        }
        return rows;
    }


    private MatchController setupMatchAndController()
    {
        Match match = new Setup()
            .withHumanPlayers(0)
            .withComputerPlayers(selectedComputerPlayers)
            .withRockSpawner(new BalancedRockSpawner())
            .withBoard(11, 18)
            .build();
        return new MatchController(match, new DummyPersistence(), 0);
    }

    private void logHeader(int currentIteration)
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" ComputerPlayerSimulation");
        System.out.println(LONG_LINE);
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
        System.out.println(LONG_LINE);
    }

}
