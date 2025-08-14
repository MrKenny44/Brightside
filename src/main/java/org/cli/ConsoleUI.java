package org.cli;

//import org.controller.MatchController;
import org.controller.MatchController;
import org.controller.MatchProxy;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.cards.Card;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
import org.observer.MatchObserver;
import org.observer.UIState;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/*
    Currently not supported:
        Customizing new Match via CLI, Saving and loading matches, Opening manual
 */

public class ConsoleUI implements MatchObserver
{

    MatchProxy controller;
    Scanner scanner;

    boolean running;
    UIState uiState;

    public ConsoleUI()
    {
        scanner = new Scanner(System.in);
        List<ComputerPlayer> players = new ArrayList<>();/*
        ComputerPlayer player1 = new ClosedBot(101, new MaximizeGain());
        players.add(player1);
        ComputerPlayer player2 = new ClosedBot(102, new MaximizeGain());
        players.add(player2);*/
        ComputerPlayer player3 = new ClosedBot(202, new MaximizeGain());
        players.add(player3);
        ComputerPlayer player4 = new ClosedBot(203, new MaximizeGain());
        players.add(player4);
        ComputerPlayer player5 = new ClosedBot(204, new MaximizeGain());
        players.add(player5);
/*
        ComputerPlayer player6 = new ClosedBot(6, new MaximizeGain());
        players.add(player6);
        ComputerPlayer player7 = new ClosedBot(7, new MaximizeGain());
        players.add(player7);
        ComputerPlayer player8 = new ClosedBot(8, new MaximizeGain());
        players.add(player8);
        ComputerPlayer player9 = new ClosedBot(9, new MaximizeGain());
        players.add(player9);
        ComputerPlayer player10 = new ClosedBot(10, new MaximizeGain());
        players.add(player10);*/
        controller = new MatchController(
                new Setup()
                .withHumanPlayers(1)
                .withComputerPlayers(players)
                .withBoard(5,6)
                .withRockSpawner(new MeanRockSpawner())
                .build());
        controller.registerObserver(this);

    }

    public void run()
    {
        Printer.printStartScreen();
        Printer.printMsg("'start' - Spiel starten", true);
        Printer.printMsg("'exit' - Spiel beenden", true);
        Scanner scanner = new Scanner(System.in);
        while(!running)
        {
            if(scanner.hasNextLine())
            {
                String line = scanner.nextLine();
                if(line.equalsIgnoreCase("exit"))
                {
                    showGameOver();
                    return;
                }
                if(line.equalsIgnoreCase("start"))
                {
                    running = true;
                }
            }
        }
        Printer.printMsg("Spiel gestartet", true);
        controller.checkAndHandleNextPlayer();
        while (running)
        {
            if (!controller.computerPlayerIsProcessing())
            {
                switch (uiState)
                {
                    case IDLE ->
                    {
                        takeNextAction();
                    }
                    case CARD -> takeNextCard();
                    case COORD -> takeNextCoord();
                }
            }
        }
        showGameOver();
    }

    public static void main(String[] args)
    {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        ConsoleUI ui = new ConsoleUI();
        ui.run();
    }

    @Override
    public void update(UIState uiState)
    {
        setUiState(uiState);
        if(uiState != this.uiState.COMPUTING)
        {
            Printer.printMsg("================ UPDATING ================", true);
            if(!controller.getTranscript().isEmpty())
            {
                Printer.printLastMove(controller.getTranscript());
            }
            showBoard();
        }
        if(controller.currentPlayerIsHuman())
        {
            switch (uiState)
            {
                case IDLE -> showIdleOpportunities();
                case CARD -> showPlayerHand();
                case COORD -> showCoordNeeded();
            }
        }
        else
        {
            switch (uiState)
            {
                case COMPUTING ->
                    Printer.printMsg("standby: bot S"
                        + controller.currentPlayer().getPlayerID()
                        + " calculates best decisions", true);
                case DELAY -> delayProcess();
            }
        }

        if(controller.isGameOver())
        {
            running = false;
        }
    }

    private void takeNextCoord()
    {
        if(scanner.hasNext())
        {
            String coord = scanner.next();
            Set<String> possiblesAnnotations
                = getCoordinatesAsTranscriptAnnotation(controller.possibleTargets());
            if(possiblesAnnotations.contains(coord))
            {
                int lane = (char) (coord.charAt(0) - 65 + 1);
                int progress = Integer.parseInt(coord.substring(1));
                Coordinate c = new Coordinate(lane, progress);
                controller.setTargetAndExecuteMove(c);
            }
            else if(coord.equals("back"))
            {
                setUiState(uiState.IDLE);
                showBoard();
                showIdleOpportunities();
            }
            else
            {
                Printer.printAsWarning("Eingabe ungültig");
                showBoard();
                showCoordNeeded();
            }
        }
    }

    private void takeNextAction()
    {
        if(controller.currentPlayerIsHuman())
        {
            String action = scanner.next();
            if(stringIsNumeric(action))
            {
                switch (action)
                {
                    case "1":
                        setUiState(uiState.CARD);
                        showBoard();
                        showPlayerHand();
                        break;
                    case "2":
                        controller.endTurn();
                        break;
                    case "3":
                        controller.resetTurn();
                        break;
                    case "4":
                        Printer.printAsWarning("Das Spiel wird nicht gespeichert!\n"
                            + "Sind Sie sicher, dass Sie das Spiel beenden wollen?");
                        Printer.printMsg("'ja' - beenden", true);
                        Printer.printMsg("'nein' - zurück", true);
                        if(terminationConfirmed())
                        {
                            running = false;
                        }
                        else
                        {
                            showIdleOpportunities();
                        }
                        break;
                    default:
                        Printer.printAsWarning("Es sind nur die Ziffern 1-4 gültig.");
                        showIdleOpportunities();
                        break;
                }
            }
            else
            {
                Printer.printAsWarning("Es sind nur die Ziffern 1-4 gültig.");
                showIdleOpportunities();
            }
        }
    }

    private boolean terminationConfirmed()
    {
        while(scanner.hasNext())
        {
            String action = scanner.next();
            if(action.equals("ja"))
            {
                return true;
            }
            else if (action.equals("nein"))
            {
                return false;
            }
            Printer.printAsWarning("Falsche Eingabe!\n"
                + "Sind Sie sicher, dass Sie das Spiel beenden wollen?");
            Printer.printMsg("'ja' - beenden", true);
            Printer.printMsg("'nein' - zurück", true);
        }
        return false;
    }

    private void takeNextCard()
    {
        if (scanner.hasNext())
        {
            String card = scanner.next();
            if(stringIsNumeric(card))
            {
                int index = Integer.parseInt(card)-1;
                if(cardIsInBound(index))
                {
                    Card c = controller.currentHand().get(index);
                    controller.chooseCardAndExecute(c);
                    if(playingCardIsNotPossible())
                    {
                        Printer.printAsWarning("Karte kann nicht gespielt werden.");
                        showBoard();
                        showPlayerHand();
                    }
                }
                else
                {
                    Printer.printAsWarning("Falsche Eingabe: " + card);
                    showBoard();
                    showPlayerHand();
                }
            }
            else if(card.equals("back"))
            {
                setUiState(uiState.IDLE);
                showBoard();
                showIdleOpportunities();
            }
        }
    }

    private boolean playingCardIsNotPossible()
    {
        return controller.possibleTargets().isEmpty() && controller.requiredFields() == -1;
    }

    private void showBoard()
    {
        Printer.printBoard(
                controller.getMatch().activePlayers(),
                controller.board(),
                controller.getMatch().board().maxLane(),
                controller.getMatch().board().maxProgress());
    }


    private void showCoordNeeded()
    {
        int amount = controller.requiredFields() - controller.targetIndex();
        Set<String> possibles = getCoordinatesAsTranscriptAnnotation(controller.possibleTargets());
        Printer.printPossibleTargets(amount, possibles);
        Printer.printBackOption();
    }

    private void showIdleOpportunities()
    {
        Printer.printCurrentPlayer(controller.currentPlayer().getPlayerID());
        Printer.printIdleOptions();
    }

    private void showPlayerHand()
    {
        Printer.printCurrentPlayer(controller.currentPlayer().getPlayerID());
        Printer.printPlayerHand(controller.currentHand());
        Printer.printBackOption();
    }

    private void showGameOver()
    {
        if(controller.isGameOver())
        {
            Printer.printEndScreen(controller.winners(), controller.currentPlayer().getPlayerID());
        }
        else
        {
            Printer.printMsg("Partie wurde beendet.", true);
        }

    }

    private boolean stringIsNumeric(String str)
    {
        try
        {
            Integer.parseInt(str);
            return true;
        }
        catch (NumberFormatException e)
        {
            return false;
        }
    }

    private void setUiState(UIState UIState)
    {
        this.uiState = UIState;
    }

    private boolean cardIsInBound(int card)
    {
        return card >= 0 && card < controller.currentHand().size();
    }

    private Set<String> getCoordinatesAsTranscriptAnnotation(List<Coordinate> possibles)
    {
        Set<String> annotations = new HashSet<>();
        for (Coordinate c : possibles)
        {
            char lane = (char) (c.lane() + 65 - 1);
            String annotation =  lane + "" + c.progress();
            annotations.add(annotation);
        }
        return annotations;
    }

}
