package org.simulation;

import java.util.*;
import java.util.function.Supplier;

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
	private static final List<String> defaultBots = List.of("Navi", "Pirat");

	int iterations = DEFAULT_ITERATIONS;
	List<Supplier<ComputerPlayer>> selectedCPUPlayers = new ArrayList<>();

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
			case 3 -> selectAllAdaptiveBots();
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

	private List<Supplier<ComputerPlayer>> selectCPUPlayersWithExclusion(List<String> excludedNames)
	{
		List<Supplier<ComputerPlayer>> cpuSuppliers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (BotConfigElement bot : config.elements())
		{
			if (!excludedNames.contains(bot.displayName()))
			{
				cpuSuppliers.add(bot::createComputerPlayer);
			}
		}
		return cpuSuppliers;
	}

	private List<Supplier<ComputerPlayer>> selectCPUPlayersOnlyIncludes(List<String> includedNames)
	{
		List<Supplier<ComputerPlayer>> cpuSuppliers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (String name : includedNames)
		{
			for (BotConfigElement bot : config.elements())
			{
				if (name.equals(bot.displayName()))
				{
					cpuSuppliers.add(bot::createComputerPlayer);
				}
			}
		}
		return cpuSuppliers;
	}

	private static List<Supplier<ComputerPlayer>> selectAllCPUPlayers()
	{
		List<Supplier<ComputerPlayer>> cpuSuppliers = new ArrayList<>();
		BotConfigLoader config = new BotConfigLoader();
		for (BotConfigElement bot : config.elements())
		{
			cpuSuppliers.add(bot::createComputerPlayer);
		}
		return cpuSuppliers;
	}

	private static List<Supplier<ComputerPlayer>> selectAllClosedBots()
	{
		List<Supplier<ComputerPlayer>> allSuppliers = selectAllCPUPlayers();
		List<Supplier<ComputerPlayer>> closedSuppliers = new ArrayList<>();
		for (Supplier<ComputerPlayer> supplier : allSuppliers)
		{
			if (supplier.get() instanceof ClosedBot)
			{
				closedSuppliers.add(supplier);
			}
		}
		return closedSuppliers;
	}

	private static List<Supplier<ComputerPlayer>> selectAllAdaptiveBots()
	{
		List<Supplier<ComputerPlayer>> allSuppliers = selectAllCPUPlayers();
		List<Supplier<ComputerPlayer>> adaptiveSuppliers = new ArrayList<>();
		for (Supplier<ComputerPlayer> supplier : allSuppliers)
		{
			if (supplier.get() instanceof AdaptiveBot)
			{
				adaptiveSuppliers.add(supplier);
			}
		}
		return adaptiveSuppliers;
	}

	private List<Supplier<ComputerPlayer>> selectDefaultBots()
	{
		List<Supplier<ComputerPlayer>> allSuppliers = selectAllCPUPlayers();
		List<Supplier<ComputerPlayer>> defaultSuppliers = new ArrayList<>();
		for (Supplier<ComputerPlayer> supplier : allSuppliers)
		{
			ComputerPlayer bot = supplier.get();
			if (defaultBots.contains(bot.name()))
			{
				defaultSuppliers.add(supplier);
			}
		}
		return defaultSuppliers;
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
