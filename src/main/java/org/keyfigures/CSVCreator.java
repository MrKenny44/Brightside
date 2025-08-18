package org.keyfigures;

import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;
import java.util.Map;

public class CSVCreator
{
	public static final String CSV_FOLDER = "src/csv";

	public CSVCreator(Map<String, KeyFigureHolder> information)
	{
	}

	public static void writeLineByLine(String[] keys, String[][] vals, boolean quotes)
	{
		File directory = new File(CSV_FOLDER);
		if(!directory.exists() && !directory.mkdir())
		{
			throw new RuntimeException("Couldn't create folder " + CSV_FOLDER);
		}

		String fileName = new Date().getTime() + ".csv";
		File file = new File(CSV_FOLDER + File.separator + fileName);
		try (CSVWriter writer = new CSVWriter(new FileWriter(file)))
		{
			writer.writeNext(keys);
			for(String[] line : vals)
			{
				writer.writeNext(line, quotes);
			}
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

}
