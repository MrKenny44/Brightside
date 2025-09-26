package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.match.Setup;
import org.saveload.AutoSave;
import org.cli.Menu.NamedOption;
import org.cli.Menu.Option;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.*;

/*
	Currently not supported:
		Customizing new Match via CLI, Saving and loading matches, Opening manual
*/

public class ConsoleUI
{

    private final MatchController controller;
	private final Menu menu;
    private boolean running = true;

	public ConsoleUI()
    {
        this.menu = new Menu(System.out, new Scanner(System.in));

		/*
		Bots don't work yet in CLI.

		List<ComputerPlayer> players = new ArrayList<>();
        ComputerPlayer player3 = new ClosedBot(new MaximizeGain());
        players.add(player3);
        ComputerPlayer player4 = new ClosedBot(new MaximizeGain());
        players.add(player4);
        ComputerPlayer player5 = new ClosedBot(new MaximizeGain());
        players.add(player5);
        */
        controller = new MatchController(
			new Setup()
                .withHumanPlayers(4)
                //.withComputerPlayers(players)
                .withRockSpawner(new MeanRockSpawner())
                .build(),
                new AutoSave());
    }

    public static void main(String[] args)
    {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        ConsoleUI ui = new ConsoleUI();
        ui.enterMainMenu();
    }

	public void enterMainMenu()
	{
		Printer.printStartScreen();
		menu.askNamedActions("",
			new NamedOption("start", "Spiel starten", this::enterGameLoop),
			new NamedOption("exit", "Spiel beenden", this::endGame)
		);
	}

	private void endGame()
	{
		Printer.printMsgBold("Spiel beendet");
		System.exit(0);
	}

	private void enterGameLoop()
	{
		Printer.printMsgBold("Spiel gestartet");
		controller.startMatch();

		while(running)
		{
			showBoard();

			menu.askNumberedActions(
				currentPlayerDescription(),
				new Option("Karte spielen", this::letPlayerChooseCard),
				new Option("Zug beenden", controller::endTurn),
				new Option("Zug zurücksetzen", controller::resetTurn),
				new Option("Spiel beenden", () -> running = false )
			);
		}

		endGame();

		// The CLI is being reworked completely
		// because the observer pattern is being removed.
	}

	private void letPlayerChooseCard()
	{
		var selectedCard = menu.askNumberedObjects(
			"Wähle eine Karte.",
			controller.currentHand(),
			card -> card.getClass().getSimpleName());

		controller.chooseCardAndExecuteIfReady(selectedCard);

		letPlayerChooseTarget();
	}

	private void letPlayerChooseTarget()
	{
		while(controller.stillRequiredTargets() > 0)
		{
			var selectedTarget = menu.askNamedObjectsCompact(
				"Wähle ein Ziel:",
				controller.possibleTargets().orElseThrow(),
				Coordinate::transcribe
			);

			controller.chooseTargetAndExecuteMoveIfReady(selectedTarget);
		}
	}

	private String currentPlayerDescription()
	{
		int playerID = controller.currentPlayer().getPlayerID();
		return "Spieler S%s".formatted(playerID);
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
