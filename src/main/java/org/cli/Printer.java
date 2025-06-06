package org.cli;

import org.model.board.Coordinate;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;

import java.util.HashMap;
import java.util.List;
import java.util.Set;

public class Printer
{

    static final String shipASCII
        =
            """
                                            |
                                            |
                                            |
                                    |       |
                                    |      ---
                                   ---     '-'
                                   '-'  ____|_____
                                ____|__/    |    /
                               /    | /     |   /
                              /     |(      |  (
                             (      | \\     |   \\
                              \\     |  \\____|____\\   /|
                              /\\____|___`---.----` .' |
                          .-'/      |  \\    |__.--'    \\
                        .'/ (       |   \\   |.          \\
                     _ /_/   \\      |    \\  | `.         \\
                      `-.'    \\.--._|.---`  |   `-._______\\
                         ``-.-------'-------'------------/
                             `'._______________________.'
                    """;

    static final String brightsideASCII
        =
            """
                    ______      _       _     _       _     _     \s
                    | ___ \\    (_)     | |   | |     (_)   | |    \s
                    | |_/ /_ __ _  __ _| |__ | |_ ___ _  __| | ___\s
                    | ___ \\ '__| |/ _` | '_ \\| __/ __| |/ _` |/ _ \\
                    | |_/ / |  | | (_| | | | | |_\\__ \\ | (_| |  __/
                    \\____/|_|  |_|\\__, |_| |_|\\__|___/_|\\__,_|\\___|
                                   __/ |                          \s
                                  |___/                           \s""";


    static final String BOLD = "\033[0;1m";
    static final String RESET = "\033[0m";

    static final String RED_COLOR = "\u001B[31m";

    static final String PLAY_CARD = "1 - Karte spielen";
    static final String END_TURN = "2 - Zug beenden";
    static final String RESET_TURN = "3 - Zug zurücksetzen";
    static final String END_GAME = "4 - Spiel beenden";
    static final String BACK = "'back' - zurück";
    static final String END = "SPIEL VORBEI";

    static final String LEFT_SPACING = "\t  ";
    static final String LEFT_SPACING_DELIMITER = "\t |";

    static String textbf(String msg)
    {
        return BOLD + msg + RESET;
    }

    static void printAsWarning(String msg)
    {
        System.out.println(textbf(RED_COLOR + msg));
    }

    static void printMsg(String msg, boolean bold)
    {
        if (bold)
        {
            System.out.println(textbf(msg));
        }
        else
        {
            System.out.println(msg);
        }

    }

    static void printCurrentPlayer(int playerID)
    {
        System.out.println(playerAsString(playerID));
    }

    static void printIdleOptions()
    {
        System.out.println(PLAY_CARD);
        System.out.println(END_TURN);
        System.out.println(RESET_TURN);
        System.out.println(END_GAME);
    }

    static void printBackOption()
    {
        System.out.println(BACK);
    }

    static void printPossibleTargets(int amount, Set<String> possibles)
    {
        System.out.println("Es werden noch " + amount + " Koordinate(n) benötigt");
        System.out.println("Gib " + textbf("eine")
            + " Koordinate nach dem folgendem Schema ein: G7 ");
        System.out.println("Folgende Koordinaten können für die gewählte Karte ausgewählt werden:");
        System.out.println(possibles);
    }

    static void printPlayerHand(List<Card> hand)
    {
        printMsg("Karte per Ziffer auswählen!", true);
        System.out.println(currentHandAsString(hand));
    }

    static void printStartScreen()
    {
        System.out.println(shipASCII);
        System.out.println(brightsideASCII);
    }

    static void printEndScreen(List<Integer> winners, int lastPlaceID)
    {
        System.out.println(textbf(END));
        System.out.println(winnersAsString(winners, lastPlaceID));
    }

    static void printBoard(List<Integer> activePlayers
        , HashMap<Coordinate, Entity> boardLayout
        , int maxLane, int maxProgress)
    {
        System.out.println(boardAsString(activePlayers, boardLayout, maxLane, maxProgress));
    }

    static void printLastMove(String transcript)
    {
        System.out.println(textbf("Zuletzt gespielter Spielzug: ")
            + latestTranscriptInput(transcript));
    }

    private static String playerAsString(int playerID)
    {
        return "Spieler S"
            + playerID
            + "\n";
    }



    private static String currentHandAsString(List<Card> hand)
    {
        StringBuilder sb = new StringBuilder();
        sb.append(Printer.textbf("Handkarten:\n"));
        for(int i = 0; i < hand.size(); i++)
        {
            Card c = hand.get(i);
            sb.append(c.getClass().getSimpleName())
                .append(" ")
                .append("[").append(i+1).append("]")
                .append("\n");
        }
        return sb.toString();
    }

    private static String winnersAsString(List<Integer> winners, int lastPlaceID)
    {
        StringBuilder sb = new StringBuilder();
        int place = 1;
        for(int id : winners)
        {
            sb.append("Platz ").append(place++).append(": ").append(playerAsString(id));
        }
        sb.append("Platz ").append(place).append(": ").append(playerAsString(lastPlaceID));
        return sb.toString();
    }

    private static String boardAsString(List<Integer> activePlayers
        , HashMap<Coordinate, Entity> boardLayout
        , int maxLane, int maxProgress)
    {
        int spacing = calculateBoardSpacing(activePlayers);
        String whiteSpace = " ".repeat(spacing);
        StringBuilder board = new StringBuilder();
        // ABC...
        board.append(LEFT_SPACING).append(horizontalAnnotation(maxLane, spacing));
        // ___ ...
        board.append(LEFT_SPACING).append("_".repeat((maxLane * ((spacing * 2) + 1)))).append("\n");
        // board
        for (int i = maxProgress; i >= 1; i--)
        {
            for (int j = 1; j <= maxLane; j++)
            {
                if(j == 1)
                {
                    board.append(i).append(LEFT_SPACING_DELIMITER);
                }
                Coordinate c = new Coordinate(j, i);
                if(boardLayout.containsKey(c))
                {
                    Entity e = boardLayout.get(c);
                    board.append(entityAsString(e, spacing, whiteSpace));
                }
                else
                {
                    board.append(whiteSpace).append("-").append(whiteSpace);
                }
            }
            board.append("\n");
        }
        return board.toString();
    }

    private static String entityAsString(Entity e, int spacing, String whiteSpace)
    {
        return switch (e)
        {
            case Ship _ ->
            {
                int id = ((Ship) e).playerID();
                yield formatIDWithSpacing(id, spacing);
            }
            case Rock _ -> whiteSpace + "R" + whiteSpace;
            case Mine _ -> whiteSpace + "M" + whiteSpace;
            default -> throw new IllegalStateException("Unexpected value: " + e);
        };
    }

    private static int calculateBoardSpacing(List<Integer> activePlayers)
    {
        int max = activePlayers.getFirst();
        for (int playerID : activePlayers)
        {
            if (playerID > max)
            {
                max = playerID;
            }
        }
        int maxLength = String.valueOf(max).length();
        if(maxLength % 2 != 0)
        {
            return (maxLength + 1) / 2;
        }
        return maxLength / 2;
    }

    private static String horizontalAnnotation(int cols, int spacing)
    {
        StringBuilder sb = new StringBuilder();
        for (char i = 0; i < cols; i++)
        {
            char c = (char) (65+i);
            sb.append(" ".repeat(spacing)).append(c).append(" ".repeat(spacing));
        }
        sb.append("\n");
        return sb.toString();
    }

    private static String formatIDWithSpacing(int id, int spacing)
    {
        StringBuilder sb = new StringBuilder();
        int maxSpaceNeeded = spacing * 2 + 1 ;
        int currentSpaceOccupied = 1 + String.valueOf(id).length();
        int spaceNeeded = maxSpaceNeeded - currentSpaceOccupied;

        if(spaceNeeded % 2 == 0)
        {
            sb.append(" ".repeat(spaceNeeded/2) ).append("S").append(id)
                .append(" ".repeat(spaceNeeded/2));
        }
        else
        {
            sb.append(" ".repeat(spaceNeeded/2) ).append("S").append(id)
                .append(" ".repeat(spaceNeeded/2 + 1));
        }
        return sb.toString();
    }

    private static String latestTranscriptInput(String transcript)
    {
        String[] eachLine = transcript.split("\n");
        return eachLine[eachLine.length - 1];
    }




}
