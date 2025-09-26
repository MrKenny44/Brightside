package org.cli;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Menu
{
	private final PrintStream printer;
	private final Scanner scanner;

	public Menu(PrintStream printer, Scanner scanner)
	{
		this.printer = printer;
		this.scanner = scanner;
	}

	public void askNamedActions(String prompt, List<NamedOption> options)
	{
		println(prompt);
		for(var option : options)
		{
			println("%s - %s".formatted(option.name, option.description));
		}

		Optional<NamedOption> selectedOption = Optional.empty();

		while(selectedOption.isEmpty())
		{
			while(!scanner.hasNextLine())
			{
				Thread.onSpinWait();
			}

			var input = scanner.nextLine();
			selectedOption
				= options.stream()
					.filter(option -> option.name().equalsIgnoreCase(input))
					.findFirst();
		}

		selectedOption.get().run();
	}

	public void askNamedActions(String prompt, NamedOption... options)
	{
		askNamedActions(prompt, Arrays.asList(options));
	}

	private void println(String line)
	{
		printer.println(line);
	}

	public record NamedOption(String name, String description, Runnable action)
	{
		void run()
		{
			action.run();
		}
	}
}
