package org.cli;

import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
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
		*/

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
			showBotActions();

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

	private void showBotActions()
	{
		while(controller.currentPlayerIsComputer())
		{
			Printer.printMsg("%s denkt nach...".formatted(currentPlayerDescription()));
			var previousTurnNumber = controller.numberMoves();

			while(controller.currentPlayerIsComputer()
				&& controller.numberMoves() == previousTurnNumber)
			{
				controller.refreshBots();
			}

			showBoard();
			var transcriptLines = controller.getTranscript().split("\n");
			var lastMoveDescription = transcriptLines[transcriptLines.length - 1];
			Printer.printMsg(lastMoveDescription);
		}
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
		var currentPlayer = controller.currentPlayer();
		return currentPlayer.isHuman()
			? "Spieler S%s".formatted(currentPlayer.getPlayerID())
			: "Computer S%s".formatted(currentPlayer.getPlayerID());
	}

    private void showBoard()
    {
        Printer.printBoard(
                controller.allActivePlayerIDs(),
                controller.board(),
                controller.maxLane(),
                controller.maxProgress());
    }
}
