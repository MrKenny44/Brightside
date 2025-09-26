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

	@FunctionalInterface
	public interface Formatter<T>
	{
		String format(T object);
	}

	private record NamedObjectOption<T>(String name, T object)
	{
	}

	public void askNamedActions(String prompt, List<NamedOption> options)
	{
		println(prompt);
		for(var option : options)
		{
			println(optionEntry(option.name, option.description));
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

	public void askNamedActions(String prompt, NamedOption... options)
	{
		askNamedActions(prompt, Arrays.asList(options));
	}

	public void askNumberedActions(String prompt, List<Option> options)
	{
		println(prompt);
		for(int i=0; i<options.size(); i++)
		{
			println(optionEntry(i + 1, options.get(i).description()));
		}

		var numberInput = awaitNumberInput(options.size());

		options.get(numberInput - 1).run();
	}

	public void askNumberedActions(String prompt, Option... options)
	{
		askNumberedActions(prompt, Arrays.asList(options));
	}

	public <T> T askNumberedObjects(
		String prompt,
		List<T> objects,
		Formatter<T> descriptionGenerator)
	{
		println(prompt);

		for(int i=0; i<objects.size(); i++)
		{
			println(optionEntry(i + 1, descriptionGenerator.format(objects.get(i))));
		}

		var inputNumber = awaitNumberInput(objects.size() + 1);
		return objects.get(inputNumber - 1);
	}

	public <T> T askNamedObjectsCompact(
		String prompt,
		List<T> objects,
		Formatter<T> nameGenerator)
	{
		println(prompt);

		var options = new ArrayList<NamedObjectOption<T>>(objects.size());

		var compactOptionsView = new StringBuilder("[");
		for(int i=0; i<objects.size(); i++)
		{
			var object = objects.get(i);
			var name = nameGenerator.format(object);
			options.add(new NamedObjectOption<>(name, object));

			compactOptionsView.append(name);

			if(i != objects.size() - 1)
			{
				compactOptionsView.append(',');
			}
		}
		compactOptionsView.append(']');

		println(compactOptionsView.toString());

		Optional<T> selectedObject = Optional.empty();
		while(selectedObject.isEmpty())
		{
			var input = awaitInput();
			selectedObject = options.stream()
				.filter(option -> option.name().equals(input))
				.findFirst()
				.map(NamedObjectOption::object);
		}

		return selectedObject.get();
	}

	private String awaitInput()
	{
		while(!scanner.hasNextLine())
		{
			Thread.onSpinWait();
		}

		return scanner.nextLine();
	}

	private int awaitNumberInput(int max)
	{
		Optional<Integer> givenNumber = Optional.empty();

		while(givenNumber.isEmpty() || givenNumber.get() > max || givenNumber.get() < 1)
		{
			givenNumber = tryParse(awaitInput());
		}

		return givenNumber.get();
	}

	private Optional<Integer> tryParse(String string)
	{
		try
		{
			return Optional.of(Integer.parseInt(string));
		}
		catch(NumberFormatException _)
		{
			return Optional.empty();
		}
	}

	private String optionEntry(Object name, Object description)
	{
		return "%s - %s".formatted(name, description);
	}

	private void println(String line)
	{
		printer.println(line);
	}
}
