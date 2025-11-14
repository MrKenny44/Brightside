package org.simulation;

import java.util.*;

import org.bot_config.BotConfigElement;
import org.bot_config.BotConfigLoader;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.Player;

public class SimulationSetup
{
	static List<String> cpuNames = readCPUNames();

	private static final int DEFAULT_ITERATIONS = 5;
	private static final List<String> defaultBots = selectAllClosedBots()
		.stream()
		.map((Player::name))
		.toList();

	int iterations = DEFAULT_ITERATIONS;
	List<ComputerPlayer> selectedCPUPlayers = new ArrayList<>();

	void start()
	{
		Scanner sc = new Scanner(System.in);
		iterations = readInt(sc, "Anzahl der Iterationen eingeben:", DEFAULT_ITERATIONS);

		System.out.println("Simulierte Computergegner auswählen:");
		System.out.println("[1]\t alle");
		System.out.println("[2]\t Nur ClosedBots");
		System.out.println("[3]\t Nur AdaptiveBots");
		System.out.println("[4]\t Namen angeben die inkludiert werden");
		System.out.println("[5]\t Namen angeben die exkludiert werden");

		int choice = readInt(sc, "Bitte 1, 2, 3, 4 oder 5 eingeben:", 2);

		selectedCPUPlayers = switch (choice)
		{
			case 1 -> selectAllCPUPlayers();
			case 2 -> selectAllClosedBots();
			case 3 -> selectAllPAdaptiveBots();
			case 4 ->
			{
				List<String> included = readCpuSelection(sc,
					"Namen angeben, die inkludiert werden (Komma separiert):", cpuNames);
				yield selectCPUPlayersOnlyIncludes(included);
			}
			case 5 ->
			{
				List<String> excluded = readCpuSelection(sc,
					"Namen angeben, die exkludiert werden (Komma separiert):", cpuNames);
				if(excluded.equals(defaultBots))
				{
					yield selectDefaultBots();
				}
				yield selectCPUPlayersWithExclusion(excluded);
			}
			default ->
			{
				System.out.println("Ungültige Auswahl, nutze Default.");
				yield selectDefaultBots();
			}
		};
		sc.close();
	}


	private int readInt(Scanner sc, String prompt, int fallback)
	{
		System.out.println(prompt);
		try
		{
			int value = sc.nextInt();
			sc.nextLine();
			if(value < 1)
			{
				System.out.println("Ungültige Eingabe " + value + ", nutze Default Konfiguration: "
					+ fallback);
				return fallback;
			}
			return value;
		}
		catch (InputMismatchException _)
		{
			System.out.println("Ungültige Eingabe, nutze Default Konfiguration: " + fallback);
			sc.nextLine();
			return fallback;
		}
	}

	private List<String> readCpuSelection(Scanner sc, String prompt, List<String> cpuNames)
	{
		System.out.println(prompt);
		for (int i = 0; i < cpuNames.size(); i++)
		{
			System.out.print("[" + (i + 1) + "] " + cpuNames.get(i) + " ");
		}
		System.out.println();

		String input = sc.nextLine();
		try
		{
			return Arrays.stream(input.split(","))
				.map(String::trim)
				.filter(s -> !s.isEmpty())
				.mapToInt(Integer::parseInt)
				.mapToObj(i -> cpuNames.get(i - 1))
				.toList();
		}
		catch (Exception _)
		{
			System.out.println("Ungültige Eingabe, nutze Default: " + defaultBots);
			return defaultBots;
		}
	}

	private List<ComputerPlayer> selectCPUPlayersWithExclusion(List<String> excludedNames)
	{
		List<ComputerPlayer> cpuPlayers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (BotConfigElement bot : config.elements())
		{
			if(!excludedNames.contains(bot.displayName()))
			{
				ComputerPlayer cpu = bot.createComputerPlayer();
				cpuPlayers.add(cpu);
			}
		}
		return cpuPlayers;
	}

	private List<ComputerPlayer> selectCPUPlayersOnlyIncludes(List<String> includedNames)
	{
		List<ComputerPlayer> cpuPlayers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (String name : includedNames)
		{
			for(BotConfigElement bot : config.elements())
			{
				if(name.equals(bot.displayName()))
				{
					ComputerPlayer cpu = bot.createComputerPlayer();
					cpuPlayers.add(cpu);
				}
			}
		}
		return cpuPlayers;
	}



	private static List<ComputerPlayer> selectAllCPUPlayers()
	{
		List<ComputerPlayer> cpuPlayers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (BotConfigElement bot : config.elements())
		{
			ComputerPlayer cpu = bot.createComputerPlayer();
			cpuPlayers.add(cpu);
		}
		return cpuPlayers;
	}

	private static List<ComputerPlayer> selectAllClosedBots()
	{
		List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
		List<ComputerPlayer> selected = new ArrayList<>();
		for (ComputerPlayer bot : cpuPlayers)
		{
			if (bot instanceof ClosedBot)
			{
				selected.add(bot);
			}
		}
		return selected;
	}

	private List<ComputerPlayer> selectAllPAdaptiveBots()
	{
		List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
		List<ComputerPlayer> selected = new ArrayList<>();
		for (ComputerPlayer bot : cpuPlayers)
		{
			if (bot instanceof AdaptiveBot)
			{
				selected.add(bot);
			}
		}
		return selected;
	}

	private List<ComputerPlayer> selectDefaultBots()
	{
		List<ComputerPlayer> cpuPlayers = selectAllCPUPlayers();
		List<ComputerPlayer> selected = new ArrayList<>();
		for (ComputerPlayer bot : cpuPlayers)
		{
			if (defaultBots.contains(bot.name()))
			{
				selected.add(bot);
			}
		}
		return selected;
	}

	private static List<String> readCPUNames()
	{
		BotConfigLoader config = new BotConfigLoader();
		return config
			.elements()
			.stream()
			.map(BotConfigElement::displayName)
			.toList();
	}


}
