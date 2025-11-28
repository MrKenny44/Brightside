package org.model.board.stats;

import org.model.board.Coordinate;

import java.util.*;

public class PlayerStatistics
{
    Map<String, Integer> movesPlayed; /// Im Prinzip, wie viele Karten wurden ausgespielt.
    List<Integer> expectedNumberOfMoves; /// Erwartete Anzahl an Spielzügen pro Zug
    List<Map<String, Integer>> moveSequences; /// Reihenfolge der Spielzüge pro Zug
    List<Integer> handSizes; /// Anzahlen der Karten auf der Hand des Spielers

    List<Coordinate> positions; /// Position nach jeder Karte
    Coordinate expectedPositionAfterTurn; /// Erwartete Endposition nach einem Spielzug

    List<Integer> riskLevels; /// Risiko des Spielzugs anhand der Endposition




    int forwardMovements = 0;   /// Wie viele Felder ist der Spieler nach vorne gekommen.
                                /// Per: Forward, Steer, Hook, Ram, Maneuver

    int backwardsMovements = 0; /// Wie viele Felder wurde der Spieler nach hinten geworfen.
                                /// Per: Rock, Mine, Ram, Hook, Broadside, Maneuver, LayMines

    int sidewaysMovements = 0;  /// Wie viele Felder ist der Spieler zur Seite gesprungen.
                                /// Per: Ram, Maneuver, Steer, BroadSide

    int pathWalked = 0;         /// Summe von Bewegungen in jeglicher Richtung
    int turnsPlayed = 0;        /// abgeschlossene Spielzüge bis Spielgewinn
    int inactiveTurns = 0;      /// Spielzüge, in denen kein Move erfolgte
    int leadingTurns = 0;       /// Spielzüge, in denen der Spieler führt

    /*
        Beachte: Es werden keine Aussagen über die Auswirkungen der korrespondierenden Züge gemacht.
                 (z.B. Anzahl der Felder, die ein Schiff tatsächlich zurückgeworfen wird)
    */
    int hitsOnShips = 0;        /// Spieler trifft Gegner per  Broadside, Ram, Hook
    int targetedByShips = 0;    /// Spieler wird getroffen von Broadside, Ram, Hook
    int clearMines = 0;

    /// Spieler entfernt Hindernis (außer Schiff) per Mine
    int destroyedMines = 0;     /// Spieler entfernt Mine per Mine
    int destroyedRocks = 0;     /// Spieler entfernt Rock per Mine

    int damageMines = 0;        /// Spieler trifft Schiff per Mine (direkt/indirekt)
    int mineCollisions = 0;     /// Spieler wurde durch Mine getroffen (direkt, indirekt, drift)
    int rockCollisions = 0;     /// Spieler wurde durch Rock getroffen

    int place = 0;

    /// Platzierung des Spielers
    List<Integer> placesAtEndOfTurn;    /// gesammelte Platzierungen des Spielers am Ende des Zuges
    List<Integer> placesAtEndOfTurnInActives;   /// gesammelte Platzierungen des Spielers am
                                                /// Ende des Zuges relativ zu allen aktiven Spielern

    List<Integer> scores;  /// Evaluierter Score von Computerzügen

    List<Long> processingTimes; /// Wenn Bot, Dauer der Berechnung von Moves


    /* per evaluatePosition
    1: wenig risiko
    2: mittleres Risiko
    3: hohes Risiko
     */

    public PlayerStatistics()
    {
        movesPlayed = new HashMap<>();
        processingTimes = new ArrayList<>();
        placesAtEndOfTurn = new ArrayList<>();
        placesAtEndOfTurnInActives = new ArrayList<>();
        moveSequences = new ArrayList<>();
        positions = new ArrayList<>();
        riskLevels = new ArrayList<>();
        expectedNumberOfMoves = new ArrayList<>();
        handSizes = new ArrayList<>();
        scores = new ArrayList<>();
    }

    public void accumulateTurnStatistic(int playerID, TurnStatistics turnStatistics)
    {

    }

    public void printGameStats()
    {

        StringBuilder sb = new StringBuilder();


        sb.append("Moves Played:\n");
        for (Map.Entry<String, Integer> entry : movesPlayed.entrySet())
        {
            sb.append(String.format("  %-15s : %d\n", entry.getKey(), entry.getValue()));
        }
        sb.append("\n");
        sb.append(String.format("Progress Walked      : %d%n", progressWalked()));
        sb.append(String.format("Forward Movements    : %d%n", forwardMovements));
        sb.append(String.format("Backwards Movements  : %d%n", backwardsMovements));
        sb.append(String.format("Sideways Movements   : %d%n", sidewaysMovements));
        sb.append(String.format("Path Walked          : %d%n", pathWalked));
        sb.append(String.format("Turns Played         : %d%n", turnsPlayed));

        sb.append("\n-- Hits --\n");
        sb.append(String.format("Hits on Ships        : %d%n", hitsOnShips));
        sb.append(String.format("shipCollisions       : %d%n", targetedByShips));
        sb.append(String.format("clearMines           : %d%n", clearMines));
        sb.append(String.format("damageMines          : %d%n", damageMines));
        sb.append(String.format("mineCollisions       : %d%n", mineCollisions));
        sb.append(String.format("rockCollisions       : %d%n", rockCollisions));

        sb.append(String.format("%nFinal Place          : %d%n", place));
        sb.append("\nProcessing Times (ms):\n");
        for (int i = 0; i < processingTimes.size(); i++)
        {
            sb.append(String.format("  Turn %2d: %d ms%n", i + 1, processingTimes.get(i)));
        }
        System.out.println(sb);
    }

    public Map<String, Integer> movesPlayed()
    {
        return movesPlayed;
    }

    public int progressWalked()
    {
        return forwardMovements + backwardsMovements;
    }

    public int forwardMovements()
    {
        return forwardMovements;
    }

    public int backwardsMovements()
    {
        return backwardsMovements;
    }

    public int sidewaysMovements()
    {
        return sidewaysMovements;
    }

    public int pathWalked()
    {
        return pathWalked;
    }

    public int turnsPlayed()
    {
        return turnsPlayed;
    }

    public int inactiveTurns()
    {
        return inactiveTurns;
    }

    public int hitsOnShips()
    {
        return hitsOnShips;
    }

    public int targetedByShips()
    {
        return targetedByShips;
    }

    public int clearMines()
    {
        return clearMines;
    }

    public int destroyedMines()
    {
        return destroyedMines;
    }

    public int destroyedRocks()
    {
        return destroyedRocks;
    }

    public int damageMines()
    {
        return damageMines;
    }

    public int mineCollisions()
    {
        return mineCollisions;
    }

    public int rockCollisions()
    {
        return rockCollisions;
    }

    public int place()
    {
        return place;
    }

    public List<Long> processingTimes()
    {
        return processingTimes;
    }

    public List<Integer> placesAtEndOfTurn()
    {
        return placesAtEndOfTurn;
    }

    public List<Integer> placesAtEndOfTurnInActives()
    {
        return placesAtEndOfTurnInActives;
    }

    public int cardsPlayed()
    {
        int amount = 0;
        for(var each : movesPlayed.values())
        {
            amount += each;
        }
        return amount;
    }

    public Long sumProcessingTime()
    {
        Long totalTimes = 0L;
        for (Long time : processingTimes)
        {
            totalTimes += time;
        }
        return totalTimes;
    }

    public Long meanProcessingTime()
    {
        return sumProcessingTime() / processingTimes.size();
    }

    public Long medianProcessingTime()
    {
        List<Long> sortedTimes = processingTimes;
        Collections.sort(sortedTimes);
        return sortedTimes.get(sortedTimes.size() / 2);
    }

    public Long q3ProcessingTime()
    {
        List<Long> sortedTimes = processingTimes;
        Collections.sort(sortedTimes);
        return sortedTimes.get((int) (sortedTimes.size() * 0.75));
    }

    public int averagePlaceDuringMatch()
    {
        return placesAtEndOfTurn
            .stream()
            .mapToInt(Integer::intValue)
            .sum() / turnsPlayed;
    }

    public int averagePlaceInActives()
    {
        return placesAtEndOfTurnInActives
            .stream()
            .mapToInt(Integer::intValue)
            .sum() / turnsPlayed;
    }

    public int amountOfLeadingPositions()
    {
        return (int) placesAtEndOfTurnInActives
            .stream()
            .filter(value -> value == 1)
            .count();
    }

}