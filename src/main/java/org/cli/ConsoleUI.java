package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.cards.Card;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
import org.observer.MatchObserver;
import org.observer.UIState;
import org.saveload.AutoSave;
import org.util.UnderConstruction;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/*
	Currently not supported:
		Customizing new Match via CLI, Saving and loading matches, Opening manual
*/

public class ConsoleUI implements MatchObserver
{

    MatchController controller;
    Scanner scanner;

    boolean running;
    UIState uiState;

    public ConsoleUI()
    {
        scanner = new Scanner(System.in);
        List<ComputerPlayer> players = new ArrayList<>();
        ComputerPlayer player3 = new ClosedBot(new MaximizeGain());
        players.add(player3);
        ComputerPlayer player4 = new ClosedBot(new MaximizeGain());
        players.add(player4);
        ComputerPlayer player5 = new ClosedBot(new MaximizeGain());
        players.add(player5);
        controller = new MatchController(
			new Setup()
                .withHumanPlayers(1)
                .withComputerPlayers(players)
                .withRockSpawner(new MeanRockSpawner())
                .build(),
                new AutoSave());
    }

    public static void main(String[] args)
    {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        ConsoleUI ui = new ConsoleUI();
        ui.run();
    }

	public void run()
	{
		scanner = new Scanner(System.in);
		Printer.printStartScreen();
		Printer.printMsgBold("'start' - Spiel starten");
		Printer.printMsgBold("'exit' - Spiel beenden");

		var mainMenuCommand = takeMainMenuCommand();
		if(mainMenuCommand.equals(MainMenuCommand.EXIT))
		{
			Printer.printMsgBold("Spiel beendet.");
			return;
		}

		Printer.printMsgBold("Spiel gestartet");
		controller.startMatch();

		while(running)
		{
			showPossiblePlayerActions();
			takeNextAction();
			// The CLI is being reworked completely
			// because the observer pattern is being removed.
			throw new UnderConstruction();
		}
		showGameOver();
	}

	private MainMenuCommand takeMainMenuCommand()
	{
		while(true)
		{
			if(!scanner.hasNextLine())
			{
				continue;
			}

			var line = scanner.nextLine();

			if(line.equalsIgnoreCase("exit"))
			{
				return MainMenuCommand.START;
			}
			else if(line.equalsIgnoreCase("start"))
			{
				return MainMenuCommand.EXIT;
			}

		}
	}

	private enum MainMenuCommand
	{
		START,
		EXIT
	}

    @Override
    public void update(UIState uiState)
    {
        setUiState(uiState);
        if(uiState != UIState.BOT_IS_COMPUTING)
        {
            Printer.printMsgBold("================ UPDATING ================");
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
                case PLAYER_IS_CHOOSING_ACTION -> showPossiblePlayerActions();
                case PLAYER_IS_CHOOSING_CARD -> showPlayerHand();
                case PLAYER_IS_CHOOSING_TARGETS -> showCoordNeeded();
			}
        }
        else
        {
            switch (uiState)
            {
                case BOT_IS_COMPUTING ->
                    Printer.printMsg("standby: bot S"
                        + controller.currentPlayer().getPlayerID()
                        + " calculates best decisions");
                case BOT_IS_DELAYING_MOVE -> delayProcess();
			}
        }

        if(controller.isMatchOver())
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
                = getCoordinatesAsTranscriptAnnotation(
                	controller.possibleTargets()
						.orElse(List.of()));
            if(possiblesAnnotations.contains(coord))
            {
                int lane = (char) (coord.charAt(0) - 65 + 1);
                int progress = Integer.parseInt(coord.substring(1));
                Coordinate c = new Coordinate(lane, progress);
                controller.chooseTargetAndExecuteMoveIfReady(c);
            }
            else if(coord.equals("back"))
            {
                setUiState(UIState.PLAYER_IS_CHOOSING_ACTION);
                showBoard();
                showPossiblePlayerActions();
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
                        setUiState(UIState.PLAYER_IS_CHOOSING_CARD);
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
                        Printer.printMsgBold("'ja' - beenden");
                        Printer.printMsgBold("'nein' - zurück");
                        if(terminationConfirmed())
                        {
                            running = false;
                        }
                        else
                        {
                            showPossiblePlayerActions();
                        }
                        break;
                    default:
                        Printer.printAsWarning("Es sind nur die Ziffern 1-4 gültig.");
                        showPossiblePlayerActions();
                        break;
                }
            }
            else
            {
                Printer.printAsWarning("Es sind nur die Ziffern 1-4 gültig.");
                showPossiblePlayerActions();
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
            Printer.printMsgBold("'ja' - beenden");
            Printer.printMsgBold("'nein' - zurück");
        }
        return false;
    }

    private void takeNextCard()
    {
        if(!scanner.hasNext())
        {
            return;
        }

        String card = scanner.next();

        if(card.equals("back"))
        {
            setUiState(UIState.PLAYER_IS_CHOOSING_ACTION);
            showBoard();
            showPossiblePlayerActions();
            return;
        }

        if(!stringIsNumeric(card))
        {
            return;
        }

        int index = Integer.parseInt(card) - 1;

        if(!cardIsInBound(index))
        {
            Printer.printAsWarning("Falsche Eingabe: " + card);
            showBoard();
            showPlayerHand();
            return;
        }

        Card c = controller.currentHand().get(index);
        controller.chooseCardAndExecuteIfReady(c);

        if(playingCardIsNotPossible())
        {
            Printer.printAsWarning("Karte kann nicht gespielt werden.");
            showBoard();
            showPlayerHand();
        }
    }

    private boolean playingCardIsNotPossible()
    {
        return controller.moveInProgressIsImpossible();
    }

    private void showBoard()
    {
        Printer.printBoard(
                controller.allActivePlayerIDs(),
                controller.board(),
                controller.maxLane(),
                controller.maxProgress());
    }


    private void showCoordNeeded()
    {
        int amount = controller.stillRequiredTargets();
        Set<String> possibles
        	= getCoordinatesAsTranscriptAnnotation(
        		controller.possibleTargets()
					.orElse(List.of()));
        Printer.printPossibleTargets(amount, possibles);
        Printer.printBackOption();
    }

    private void showPossiblePlayerActions()
    {
        Printer.printCurrentPlayer(controller.currentPlayer().getPlayerID());
        Printer.printActions();
    }

    private void showPlayerHand()
    {
        Printer.printCurrentPlayer(controller.currentPlayer().getPlayerID());
        Printer.printPlayerHand(controller.currentHand());
        Printer.printBackOption();
    }

    private void showGameOver()
    {
        if(controller.isMatchOver())
        {
            Printer.printEndScreen(controller.winners(), controller.currentPlayer().getPlayerID());
        }
        else
        {
            Printer.printMsgBold("Partie wurde beendet.");
        }
    }

    private boolean stringIsNumeric(String str)
    {
        try
        {
            Integer.parseInt(str);
            return true;
        }
        catch (NumberFormatException _)
        {
            return false;
        }
    }

    private void setUiState(UIState uiState)
    {
        this.uiState = uiState;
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
