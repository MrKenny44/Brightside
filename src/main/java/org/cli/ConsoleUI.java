package org.cli;

import org.cli.Menu.NoneOption;
import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.MaximizeGain;
import org.online.ClientMatch;
import org.online.HostMatch;
import org.online.rawnetwork.ConnectionListener;
import org.online.rawnetwork.FaultyConnection;
import org.online.rawnetwork.InMemoryConnection;
import org.online.rawnetwork.SocketConnection;
import org.saveload.AutoSave;
import org.cli.Menu.NamedOption;
import org.cli.Menu.Option;
import org.saveload.DummyPersistence;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;

/*
	Currently not supported:
		Customizing new Match via CLI, Saving and loading matches, Opening manual
*/

public class ConsoleUI
{
	private final Menu menu = new Menu(System.out, new Scanner(System.in));
	private boolean running = true;
	private final PrintStream printer;
	private MatchController controller;
	private BrightsideFormatter formatter;
	private boolean shouldShowOtherPlayersMoves = true;

    private static final NoneOption DEFAULT_BACK_OPTION = new NoneOption("z",
		"zurück");

	public ConsoleUI()
    {
		this.printer = new PrintStream(System.out, true, StandardCharsets.UTF_8);
    }

    public ConsoleUI(MatchController matchController)
	{
		this();
		this.controller = matchController;
		this.formatter = new BrightsideFormatter(controller);
	}

    public static void main(String[] args)
    {
        ConsoleUI ui = new ConsoleUI();
        ui.enterMainMenu();
    }

	public void enterMainMenu()
	{
		printer.println(BrightsideFormatter.startScreen());
		menu.askNamedActions("",
			new NamedOption("start", "Lokale Partie starten", this::startLocalMatch),
			new NamedOption("host", "Online-Partie erstellen", this::startHostMatch),
			new NamedOption("join", "Online-Partie beitreten", this::startClientMatch),
			new NamedOption("test", "Online-Partie lokal simulieren", this::startFakeRemoteMatch),
			new NamedOption("exit", "Spiel beenden", this::endGame)
		);
	}

	private void startFakeRemoteMatch()
	{
		var match = new Setup()
			.withHumanPlayers(2)
			.withRockSpawner(new MeanRockSpawner())
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();

		var connections = InMemoryConnection.createPair();

		var hostThread = new Thread(() ->
		{
			try(var host = new HostMatch(match, 1).connectToClient(2, connections.e1()))
			{
				controller = new MatchController(host, new DummyPersistence());
				formatter = new BrightsideFormatter(controller);
				shouldShowOtherPlayersMoves = false;
				enterGameLoop();
			}
			catch(FaultyConnection e)
			{
				printer.println("Host failed:");
				e.printStackTrace(printer);
			}
		});

		var clientThread = new Thread(() ->
		{
			try(var client = new ClientMatch(2, connections.e2()))
			{
				var clientConsole
					= new ConsoleUI(new MatchController(client, new DummyPersistence()));
				clientConsole.shouldShowOtherPlayersMoves = false;
				clientConsole.enterGameLoop();
			}
			catch(FaultyConnection e)
			{
				printer.println("Client failed:");
				e.printStackTrace(printer);
			}
		});

		hostThread.start();
		clientThread.start();
	}

	private void startLocalMatch()
	{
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

		this.formatter = new BrightsideFormatter(controller);
		enterGameLoop();
	}

	private void startHostMatch()
	{
		var port = menu.askNonNegativeNumber("Port angeben: ", 65535);

		var match = new Setup()
			.withHumanPlayers(2)
			.withRockSpawner(new MeanRockSpawner())
			.build();

		try
		(
			var serverSocket = new ServerSocket(port);
			var connection
				= new ConnectionListener(new SocketConnection(serverSocket.accept()));
			var hostmatch = new HostMatch(match,1).connectToClient(2, connection)
		)
		{
			controller = new MatchController(hostmatch, new AutoSave());

			this.formatter = new BrightsideFormatter(controller);
			enterGameLoop();
		}
		catch(IOException | FaultyConnection e)
		{
			e.printStackTrace(printer);
		}
	}

	private void startClientMatch()
	{
		var ip = menu.askLine("IP-adresse angeben: ");
		var port = menu.askNonNegativeNumber("Port angeben: ", 65535);
		try
		(
			var connectionListener = new ConnectionListener(
				new SocketConnection(new Socket(ip, port)));
			var clientMatch = new ClientMatch(2, connectionListener)
		)
		{
			controller = new MatchController(
				clientMatch,
				new AutoSave());

			this.formatter = new BrightsideFormatter(controller);
			enterGameLoop();
		}
		catch(IOException | FaultyConnection e)
		{
			e.printStackTrace(printer);
		}
	}

	private void endGame()
	{
		printer.println(formatter.boldface("Spiel beendet"));
		System.exit(0);
	}

	private void enterGameLoop()
	{
		printer.println(formatter.boldface("Spiel gestartet"));
		controller.startMatch();

		while(running)
		{
			showOtherPlayersActions();

			printer.println(formatter.describeBoard());

			if(controller.isMatchOver())
			{
				break;
			}

			menu.askNumberedActions(
				formatter.describeCurrentPlayer(),
				new Option("Karte spielen", this::letPlayerChooseCard),
				new Option("Zug beenden", controller::endTurn),
				new Option("Zug zurücksetzen", controller::resetTurn),
				new Option("Spiel beenden", () -> running = false )
			);
		}

		printer.println(formatter.describeWinners());

		endGame();
	}

	private void showOtherPlayersActions()
	{
		while(controller.isKnownToBeStale()
			|| !controller.hasTurn()
			|| controller.currentPlayerIsComputer())
		{
			if(shouldShowOtherPlayersMoves)
			{
				printer.println(formatter.describeCurrentPlayerThinking());
			}

			awaitOneActionOfAnotherPlayer();

			if(shouldShowOtherPlayersMoves)
			{
				printer.println(formatter.describeBoard());
				printer.println(formatter.describeLastMove());
			}
		}
	}

	private void awaitOneActionOfAnotherPlayer()
	{
		var previousNumberOfMoves = controller.numberMoves();
		var previousTurnID = controller.currentTurnID();

		while(controller.numberMoves() == previousNumberOfMoves
			&& controller.currentTurnID() == previousTurnID)
		{
			controller.refreshBots();
			controller.refreshRemote();
		}
	}

	private void letPlayerChooseCard()
	{
		var selectedCard = menu.askNumberedObjects(
			"Wähle eine Karte:",
			DEFAULT_BACK_OPTION,
			controller.currentHand(),
			card -> card.getClass().getSimpleName());

		if(selectedCard.isPresent())
		{
			controller.chooseCardAndExecuteIfReady(selectedCard.get());
			letPlayerChooseTargets();
		}
		else
		{
			controller.resetOngoingMove();
		}

	}

	private void letPlayerChooseTargets()
	{
		while(controller.stillRequiredTargets() > 0)
		{
			var selectedTarget = menu.askNamedObjectsCompact(
				"Wähle ein Ziel:",
				DEFAULT_BACK_OPTION,
				controller.possibleTargets().get().stream().distinct().toList(),
				Coordinate::transcribe
			);

			if(selectedTarget.isPresent())
			{
				controller.chooseTargetAndExecuteMoveIfReady(selectedTarget.get());
			}
			else
			{
				controller.resetOngoingMove();
				return;
			}
		}
	}
}
