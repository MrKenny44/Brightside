package org.cli;

import java.io.PrintStream;
import java.util.*;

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
			var input = awaitInput();

			selectedOption
				= options.stream()
					.filter(option -> option.name().equalsIgnoreCase(input))
					.findFirst();
		}

		selectedOption.get().run();
	}

	public void askNumberedActions(String prompt, List<Option> options)
	{
		askNamedActions(prompt, nameByNumbers(options));
	}

	public void askNumberedActions(String prompt, Option... options)
	{
		askNumberedActions(prompt, Arrays.asList(options));
	}

	private List<NamedOption> nameByNumbers(List<Option> options)
	{
		ArrayList<NamedOption> namedOptions = new ArrayList<>(options.size());
		for(int i=0; i<options.size(); i++)
		{
			var option = options.get(i);
			namedOptions.add(
				new NamedOption(Integer.toString(i + 1), option.description(), option.action()));
		}

		return namedOptions;
	}

	private String awaitInput()
	{
		while(!scanner.hasNextLine())
		{
			Thread.onSpinWait();
		}

		return scanner.nextLine();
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

	public record Option(String description, Runnable action)
	{
		void run()
		{
			action.run();
		}
	}
}
