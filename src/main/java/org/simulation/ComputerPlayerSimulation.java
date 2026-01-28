package org.simulation;

import org.controller.MatchController;
import org.model.board.BalancedRockSpawner;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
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
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;

import static org.simulation.StatisticColumn.*;

public class ComputerPlayerSimulation
{
	public static final String LONG_LINE = "-------------------------------------------------";
	private final int iterations;
    private final List<Supplier<ComputerPlayer>> cpuSuppliers;
    private final CSVWriter csv;

    public ComputerPlayerSimulation(int iterations, List<Supplier<ComputerPlayer>> cpuSuppliers)
    {
        this.iterations = iterations;
        this.cpuSuppliers = cpuSuppliers;
        csv = new CSVWriter();
    }

    public static void main(String[] args)
    {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        SimulationSetup setup = new SimulationSetup();
        setup.start();
        int iterations = setup.iterations;
        List<Supplier<ComputerPlayer>> cpuPlayers = setup.selectedCPUPlayers;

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
            extractStatisticsAndWriteCSV(statistics, currentIteration, controller.allPlayers());

            logCSV(currentIteration);

            currentIteration++;
        }

        csv.closeWriter();
        System.out.println(" ComputerPlayerSimulation > Finished " + iterations + " iterations");
        System.out.println(LONG_LINE);

        System.exit(0);
    }


    private void waitForGameOver(MatchController controller)
    {
        final int fps = 60;
        final long frameTimeNanos = 1_000_000_000L / fps;

        long nextFrameTime = System.nanoTime();

        while (!controller.isMatchOver())
        {
            controller.refreshBots();

            nextFrameTime += frameTimeNanos;
            long sleepTime = nextFrameTime - System.nanoTime();

            if (sleepTime > 0)
            {
                try
                {
                    Thread.sleep(
                        sleepTime / 1_000_000,
                        (int) (sleepTime % 1_000_000)
                    );
                }
                catch (InterruptedException e)
                {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    private void createCSVFile()
    {
        System.out.println("\n-------------------------------------------------");
        System.out.println(" ComputerPlayerSimulation");
        System.out.println(LONG_LINE);
        System.out.println(" > Creating CSV file");
        String[] cols = StatisticColumn.stringValues();
        csv.createCSVFile(cols);
        System.out.println(" > CSV file has been created!");
    }


    private void extractStatisticsAndWriteCSV(BoardStatistics statistics, int currentIteration,
                                              List<Player> players)
    {
        int numberRows = calculateNumberOfRows(statistics, players);
        int numberColumns = StatisticColumn.values().length;
        String[][] values = new String[numberRows][numberColumns];

        int rowIndex = 0;

        for (Player player : players)
        {

            int playerId = player.playerID();
            int turn = 1;

            for (TurnStatistics stats : statistics.statisticsList(playerId))
            {
                String[] row = new String[numberColumns];

                set(row, NAME, player.name());
                set(row, ID, playerId);
                set(row, ITERATION, currentIteration);
                set(row, FINAL_PLACE, statistics.finalPlaceOf(playerId));
                set(row, TURN, turn++);

                setSingleValues(row, stats);
                setListValues(row, stats);
                setMoveCounts(row, stats);

                values[rowIndex++] = row;
            }
        }

        csv.writeLineByLine(values, false, false);
    }

    private void setSingleValues(String[] row, TurnStatistics stats)
    {

        set(row, EXPECTED_NUM_MOVES_PLAYED, stats.expectedNumberOfMovesPlayed());
        set(row, HAND_SIZE, stats.handSize());
        set(row, RISK_LEVEL, stats.riskLevel());
        set(row, FWD_MOVEMENTS, stats.forwardMovements());
        set(row, BWD_MOVEMENTS, stats.backwardsMovements());
        set(row, SWD_MOVEMENTS, stats.sidewaysMovements());
        set(row, PATH_WALKED, stats.pathWalked());
        set(row, EXPECTED_END_POSITION,
            coordinateFormatter(stats.expectedEndPosition()), "[]");
        set(row, ACTUAL_END_POSITION,
            coordinateFormatter(stats.endPosition()), "[]");


        set(row, ACTIVE_MINES_ON_SHIPS, stats.activeMineOnShip());
        set(row, ACTIVE_MINES_ON_ROCKS, stats.activeMineOnRock());
        set(row, ACTIVE_MINES_ON_MINES, stats.activeMineOnMine());
        set(row, ACTIVE_MINE_COLLISIONS, stats.activeMineCollisions());
        set(row, ACTIVE_ROCK_COLLISIONS, stats.activeRockCollisions());

        set(row, HITS_ON_SHIPS, stats.hitsOnShips());
        set(row, TARGETED_BY_SHIPS, stats.targetedByShips());

        set(row, PASSIVE_MINE_COLLISIONS, stats.passiveMineCollisions());
        set(row, PASSIVE_ROCK_COLLISIONS, stats.passiveRockCollisions());
        set(row, PASSIVE_MINES_ON_SHIPS, stats.passiveMineOnShip());
        set(row, PASSIVE_MINES_ON_ROCKS, stats.passiveMineOnRock());

        set(row, PLACE_AT_END_OF_TURN, stats.placeAtEndOfTurn());
        set(row, PLACE_AT_END_OF_TURN_IN_ACTIVES, stats.placeAtEndOfTurnInActives());

        set(row, SCORE, stats.score());
        set(row, PROCESSING_TIME, stats.processingTime());
        set(row, INACTIVE_TURNS, stats.inactiveTurn());
        set(row, LEADING_TURNS, stats.leadingTurns());
        set(row, LEADING_ROUNDS, stats.leadingRounds());

    }

    private void setMoveCounts(String[] row, TurnStatistics stats)
    {

        Map<String, Integer> moves = stats.movesPlayed();

        set(row, LAY_MINES_MOVES,
            moves.getOrDefault(LayMinesMove.class.getSimpleName(), 0));

        set(row, FORWARD_MOVES,
            moves.getOrDefault(ForwardMove.class.getSimpleName(), 0));

        set(row, BROADSIDE_MOVES,
            moves.getOrDefault(BroadsideMove.class.getSimpleName(), 0));

        set(row, RAM_MOVES,
            moves.getOrDefault(RamMove.class.getSimpleName(), 0));

        set(row, MANEUVER_MOVES,
            moves.getOrDefault(ManeuverMove.class.getSimpleName(), 0));

        set(row, STEER_MOVES,
            moves.getOrDefault(SteerMove.class.getSimpleName(), 0));

        set(row, HOOK_MOVES,
            moves.getOrDefault(HookMove.class.getSimpleName(), 0));
    }


    private void setListValues(String[] row, TurnStatistics stats)
    {

        set(row, CARD_SEQUENCE, stats.cardSequence(), "[]");
        set(row, POSITIONS, coordinateStrList(stats.positions()), "[]");
        set(row, HIT_SEQUENCE, stats.hitSequence(), "[]");
    }

    private void set(String[] row, StatisticColumn column, Object value)
    {
        row[column.ordinal()] = String.valueOf(value);
    }

    private void set(String[] row, StatisticColumn column, Object value, String defaultValue)
    {
        row[column.ordinal()] = value == null ? defaultValue : value.toString();
    }

    private String coordinateFormatter(Coordinate coordinate)
    {
        return "[" + coordinate.lane() + "," + coordinate.progress() + "]";
    }

    private List<String> coordinateStrList(List<Coordinate> coordinates)
    {
        List<String> coords = new ArrayList<>(coordinates.size());
        for(Coordinate coord : coordinates)
        {
            coords.add(coordinateFormatter(coord));
        }
        return coords;
    }

    private int calculateNumberOfRows(BoardStatistics statistics, List<Player> players)
    {
        int rows = 0;
        for(Player player : players)
        {
            rows += statistics.statisticsList(player.playerID()).size();
        }
        return rows;
    }


    private MatchController setupMatchAndController()
    {
        List<ComputerPlayer> freshPlayers = cpuSuppliers.stream()
            .map(Supplier::get)
            .toList();

        Match match = new Setup()
            .withHumanPlayers(0)
            .withComputerPlayers(freshPlayers)
            .withTurnOrderKeptTopToBottom(false)
            .withRockSpawner(new BalancedRockSpawner())
            .withBoard(11, 18)
            .build();
        return new MatchController(match, new DummyPersistence(), 0);
    }

    private void logHeader(int currentIteration)
    {
        LocalDate date = LocalDate.now();
        LocalTime time = LocalTime.now(ZoneId.of("GMT+01:00"));

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        System.out.println("\n" + LONG_LINE);
        System.out.println(" ComputerPlayerSimulation");
        System.out.println(LONG_LINE);
        System.out.printf(" > Playing Game:              %d / %d%n", currentIteration, iterations);
        System.out.println(" > Started:                   "
            + date + " at " + time.format(timeFormatter));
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

}
