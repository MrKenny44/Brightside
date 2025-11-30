package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.entities.Entity;
import org.model.entities.Mine;
import org.model.entities.Rock;
import org.model.entities.Ship;
import org.model.player.Player;

import java.util.*;

public class BrightsideFormatter
{
	private final MatchController matchController;

	public BrightsideFormatter(MatchController matchController)
	{
		this.matchController = matchController;
	}

    private static final String SHIP_ASCII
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

    private static final String BRIGHTSIDE_ASCII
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


    private static final String BOLD = "\033[0;1m";
    private static final String RED_COLOR = "\u001B[31m";
    private static final String RESET = "\033[0m";

    private static final String LEFT_SPACING = "\t  ";
    private static final String LEFT_SPACING_DELIMITER = "\t |";

	public String boldface(String msg)
    {
        return BOLD + msg + RESET;
    }

    public String red(String msg)
	{
		return RED_COLOR + msg + RESET;
	}

	public static String startScreen()
	{
		return "%s%n%s".formatted(SHIP_ASCII, BRIGHTSIDE_ASCII);
	}

	public String describeCurrentPlayer()
	{
		var currentPlayer = matchController.currentPlayer();
		return currentPlayer.isHuman()
			? "Spieler S%s".formatted(currentPlayer.getPlayerID())
			: "Computer S%s".formatted(currentPlayer.getPlayerID());
	}

	public String describeCurrentPlayerThinking()
	{
		return "%s denkt nach...".formatted(describeCurrentPlayer());
	}

	private String playerAsString(int playerID)
    {
        return "Spieler S"
            + playerID
            + "\n";
    }

    public String describeWinners()
    {
    	var winnerIDs = matchController.winners().stream().map(Player::getPlayerID).toList();
        var lastPlaceID = matchController.allActivePlayerIDs().get(0);
        StringBuilder sb = new StringBuilder();
        int place = 1;
        for(int id : winnerIDs)
        {
            sb.append("Platz ").append(place++).append(": ").append(playerAsString(id));
        }
        sb.append("Platz ").append(place).append(": ").append(playerAsString(lastPlaceID));
        return sb.toString();
    }

    public String describeBoard()
    {
        int spacing = calculateBoardSpacing(matchController.allActivePlayerIDs());
        var boardLayout = matchController.board();
        var maxLane = matchController.maxLane();
        var maxProgress = matchController.maxProgress();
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
                    board.append(describeEntity(e, spacing, whiteSpace));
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

	public String describeLastMove()
	{
		String[] eachLine = matchController.getTranscript().split("\n");
		return eachLine[eachLine.length - 1];
	}

    private String describeEntity(Entity e, int spacing, String whiteSpace)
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

    private int calculateBoardSpacing(List<Integer> activePlayers)
    {
        int max = activePlayers.stream()
        	.max(Comparator.comparingInt(a -> a))
        	.orElse(0);
        int maxLength = String.valueOf(max).length();
        if(maxLength % 2 != 0)
        {
            return (maxLength + 1) / 2;
        }
        return maxLength / 2;
    }

    private String horizontalAnnotation(int cols, int spacing)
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

    private String formatIDWithSpacing(int id, int spacing)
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
}
