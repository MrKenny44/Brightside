package org.saveload;

import org.model.board.Coordinate;
import org.model.board.MoveResolver;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.match.Player;
import org.model.match.Setup;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MatchValidator {

    public boolean validate(Match match)
    {
        return currentPlayerIsValid(match)
                && boardIsValid(match)
                && activePlayersAreValid(match)
                && playersAreValid(match)
                && cardsAreValid(match)
                && numberTurnsIsValid(match)
                && numberRoundsIsValid(match)
                && autoSavingIsValid(match)
                && matchIsRunning(match);
    }

    private boolean currentPlayerIsValid(Match match)
    {
        int currentPlayer = match.getCurrentPlayer();
        if(!match.getActivePlayers().contains(currentPlayer))
        {
            return false;
        }
        for(Player player : match.getPlayers())
        {
            if(player.getPlayerID() == currentPlayer)
            {
                return true;
            }
        }
        return false;
    }

    private boolean boardIsValid(Match match)
    {
        MoveResolver board = match.getBoard();
        return boardIsNotNull(board)
                && boardHasMinimumDimensions(board)
                && boardLayoutIsValid(board)
                && !boardHasWinnerShip(board);

    }

    private boolean boardIsNotNull(MoveResolver board)
    {
        return board != null;
    }

    private boolean boardHasMinimumDimensions(MoveResolver board)
    {
        return board.maxLane() >= Setup.minimumBoardLane
                && board.maxProgress() >= Setup.minimumBoardProgress;
    }

    private boolean boardLayoutIsValid(MoveResolver board)
    {
        HashMap<Coordinate, Entity> boardLayout = board.boardLayout();
        if(boardLayout == null)
        {
            return false;
        }
        for (Coordinate coordinate : boardLayout.keySet())
        {
            if(coordinate == null
                    || coordinateOutOfBounds(coordinate, board)
                    || boardLayout.get(coordinate) == null
                    || (boardLayout.get(coordinate).isShip() && coordinate.progress() > board.maxProgress()-1))
            {
                return false;
            }
        }
        return true;
    }

    private boolean coordinateOutOfBounds(Coordinate coordinate, MoveResolver board)
    {
        return coordinate.lane() > board.maxLane()
                || coordinate.lane() < 1
                || coordinate.progress() > board.maxProgress()
                || coordinate.progress() < 1;
    }

    private boolean boardHasWinnerShip(MoveResolver board)
    {
        for (int player : board.winners())
        {
            try {
                board.findShip(player);
                return true;
            } catch (RuntimeException _) {
                return false;
            }
        }
        return false;
    }

    private boolean activePlayersAreValid(Match match)
    {
        MoveResolver board = match.getBoard();

        for (int player : match.getActivePlayers())
        {
            try
            {
                board.findShip(player);

            }catch(RuntimeException e)
            {
                return false;
            }
        }
        return true;
    }


    private boolean playersAreValid(Match match)
    {
        List<Player> players = match.getPlayers();
        List<Integer> winners = match.getBoard().winners();
        List<Integer> activePlayers = match.getActivePlayers();
        for(Player player : players)
        {
            if((!activePlayers.contains(player.getPlayerID()) && !winners.contains(player.getPlayerID()))
                    || (activePlayers.contains(player.getPlayerID()) && winners.contains(player.getPlayerID())))
            {
                return false;
            }
        }
        return true;
    }

    private boolean cardsAreValid(Match match)
    {

        for (Player player : match.getPlayers())
        {
            List<String> cards = new ArrayList<>();
            for (Card c : match.getCardSelection())
            {
                cards.add(c.getClass().getSimpleName());
            }
            List<Card> loadout = new ArrayList<>();
            loadout.addAll(player.getLoadout().getHand());
            loadout.addAll(player.getLoadout().getDrawPile());
            loadout.addAll(player.getLoadout().getDiscardPile());

            if(cards.size() != loadout.size())
            {
                return false;
            }
            loadout.forEach(card -> cards.remove(card.getClass().getSimpleName()));
            if(!cards.isEmpty())
            {
                return false;
            }

        }
        return true;
    }

    private boolean numberTurnsIsValid(Match match)
    {
        int numberTurns = match.getNumberTurns();
        int currentPlayerIndex = match.getActivePlayers().indexOf(match.getCurrentPlayer());
        return numberTurns >= 0
                && numberTurns < match.getActivePlayers().size()
                && numberTurns == currentPlayerIndex;
    }

    private boolean numberRoundsIsValid(Match match)
    {
        int numberRounds = match.getNumberRounds();
        return numberRounds > 0;
    }

    private boolean autoSavingIsValid(Match match)
    {
        return match.getAutoSaving() != null;
    }

    private boolean matchIsRunning(Match match)
    {
        return match.isRunning();
    }

}
