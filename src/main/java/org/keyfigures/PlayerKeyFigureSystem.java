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

import java.util.*;

import static org.keyfigures.PlayerKeyFigure.*;

public class PlayerKeyFigureSystem
{
    int iterations;
    List<ComputerPlayer> selectedComputerPlayers;
    CSVCreator csv;

    private final String printPrefix = "KeyFigureSystem: \t";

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
        /*List<ComputerPlayer> cpuPlayers
            = selectCPUPlayersOnlyIncludes(List.of(
                "Navi", "Pirat",
            "Leuchtturm", "Spielverderber",
            "Mal-so-mal-so", "Tunnelblick", "KomBo")); */
        //List<ComputerPlayer> cpuPlayers
        // = selectCPUPlayersOnlyIncludes(List.of("Navi", "Spätzünder",
        //    "Stratege", "Zweistein", "KomBo"));
        //cpuPlayers.addAll(selectCPUPlayersOnlyIncludes(Collections.singletonList("KomBo")));
        List<ComputerPlayer> cpuPlayers = selectAllClosedBots();
        //List<ComputerPlayer> cpuPlayers = selectAllPossibleAdaptiveBots();
        //List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
        PlayerKeyFigureSystem keyFigureSystem
            = new PlayerKeyFigureSystem(5, cpuPlayers);
        keyFigureSystem.runSimulations();
    }

    private void runSimulations()
    {
        int currentIteration = 1;
        createCSVFile();
        while(currentIteration <= iterations)
        {
            System.out.println(printPrefix + "Playing Game Nr " + currentIteration);

            MatchController controller = setupMatchAndController();
            controller.startMatch();

            while (!controller.isGameOver())
            {
                Thread.onSpinWait();
            }

            BoardStatistics statistics = controller.boardStatistics().orElseThrow();
            extractStatisticsAndWriteCSV(statistics, currentIteration);

            currentIteration++;
        }
        csv.closeWriter();
        System.out.println(printPrefix + "Finished  " + iterations + " iterations");
    }



    private void createCSVFile()
    {
        System.out.println(printPrefix + "Creating CSV file");
        String[] keys = PlayerKeyFigure.stringValues();
        csv.createCSVFile(keys);
        System.out.println(printPrefix + "CSV file has been created!");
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
        System.out.println(printPrefix
            + "Writing CSV file records for iteration: " + currentIteration);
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
        return new MatchController(match, 1);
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
            System.out.print(bot.displayName() + " ");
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
}
