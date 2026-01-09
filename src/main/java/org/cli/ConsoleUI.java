package org.cli;

import org.bot_config.BotRegistry;
import org.cli.Menu.NoneOption;
import org.controller.MatchController;
import org.model.board.Coordinate;
import org.model.board.MeanRockSpawner;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.move_search.MoveSearch;
import org.model.player.strategy.move_search.move_tree.MoveTreeBuilder;
import org.online.ClientMatch;
import org.online.HostMatch;
import org.online.rawnetwork.*;
import org.saveload.AutoSave;
import org.cli.Menu.NamedOption;
import org.cli.Menu.Option;
import org.saveload.DummyPersistence;
import org.util.T2;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.Supplier;

/*
	Currently not supported:
		Customizing new Match via CLI, Saving and loading matches, Opening manual
*/

public class ConsoleUI
{
	private boolean running = true;
	private boolean shouldShowOtherPlayersMoves = true;

	private final Menu menu = new Menu(System.out, new Scanner(System.in));
	private final PrintStream printer;
	private MatchController controller;
	private BrightsideFormatter formatter;

    private static final NoneOption DEFAULT_BACK_OPTION = new NoneOption("z", "zurück");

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
			new NamedOption("testnet", "Online-Partie mit echtem Socket lokal simulieren",
				this::startFakeRemoteMatchWithRealSocket),
			new NamedOption("exit", "Spiel beenden", this::endGame)
		);
	}

	private void startFakeRemoteMatchWithRealSocket()
	{
		T2<ConnectionListener, ConnectionListener> connections;

		try
		{
			connections = SocketConnection.createLocalPair()
				.map1(ConnectionListener::new)
				.map2(ConnectionListener::new);
		}
		catch(FaultyConnection e)
		{
			e.printStackTrace(printer);
			return;
		}

		runHostAndClientParallel(connections.e1(), connections.e2());
	}

	private void startFakeRemoteMatch()
	{
		var connections = InMemoryConnection.createPair();

		runHostAndClientParallel(connections.e1(), connections.e2());
	}

	private void runHostAndClientParallel(Connection aToB, Connection bToA)
	{
		var match = match2P();

		var clientThread = new Thread(() ->
		{
			try(var client = new ClientMatch(2, aToB))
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

		clientThread.start();

		try(var host = new HostMatch(match, 1).connectToClient(2, bToA))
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
	}

	private void startLocalMatch()
	{
		var match = match1Pvs3CPU();

		controller = new MatchController(match, new AutoSave());

		this.formatter = new BrightsideFormatter(controller);
		enterGameLoop();
	}

	private void startHostMatch()
	{
		var match = match2P();

		Connection connection;

		try(var serverSocket = new ServerSocket(0))
		{
			printer.printf("Erwarte eingehende Verbindung auf Port %s%n",
				serverSocket.getLocalPort());
			connection = new ConnectionListener(new SocketConnection(serverSocket.accept()));
		}
		catch(FaultyConnection | IOException e)
		{
			e.printStackTrace(printer);
			return;
		}

		try
		(
			connection;
			var hostmatch = new HostMatch(match, 1).connectToClient(2, connection)
		)
		{
			controller = new MatchController(hostmatch, new AutoSave());

			this.formatter = new BrightsideFormatter(controller);
			enterGameLoop();
		}
		catch(FaultyConnection e)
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
		printer.println(BrightsideFormatter.boldface("Spiel beendet"));
		System.exit(0);
	}

	private void enterGameLoop()
	{
		printer.println(BrightsideFormatter.boldface("Spiel gestartet"));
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

			controller.refreshRemote();
		}

		printer.println(formatter.describeWinners());

		endGame();
	}

	private void showOtherPlayersActions()
	{
		while(controller.isKnownToBeStale()
			|| !controller.hasTurn()
			|| controller.currentPlayer().isComputer())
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

	private Match match1Pvs3CPU()
	{
		Supplier<BotStrategy> strategySupplier
			= BotRegistry.STRATEGY_FACTORIES.get("MaximizeGain");
		Supplier<MoveSearch> moveSearchSupplier
			= BotRegistry.MOVE_SEARCH_FACTORIES.get("DefaultMoveTree");

		return new Setup()
			.withHumanPlayers(1)
			.withComputerPlayers(
				new ClosedBot(strategySupplier.get(), moveSearchSupplier.get()),
				new ClosedBot(strategySupplier.get(), moveSearchSupplier.get()),
				new ClosedBot(strategySupplier.get(), moveSearchSupplier.get()))
			.withRockSpawner(new MeanRockSpawner())
			.build();
	}


	private Match match2P()
	{
		return new Setup()
			.withHumanPlayers(2)
			.withRockSpawner(new MeanRockSpawner())
			.withTurnOrderKeptTopToBottom(true)
			.withTurnOrderMixed(false)
			.build();
	}
}
