package org.keyfigures;

import com.opencsv.CSVWriter;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Date;

public class CSVCreator
{
	private final String CSV_FOLDER = "src/csv";
	private String fileName;
	private CSVWriter writer;


	public void closeWriter()
	{
		try
		{
			writer.close();
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}

	}

	public void writeLineByLine(String[][] vals, boolean withQuotes, boolean closeAfter)
	{
		if(fileName == null || writer == null)
		{
			throw new IllegalStateException("CSV file has not been created");
		}
		try
		{
			for(String[] line : vals)
			{
				writer.writeNext(line, withQuotes);
			}
			writer.flush();

			if(closeAfter)
			{
				writer.close();
			}
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	public void createCSVFile(String[] keys)
	{
		File directory = new File(CSV_FOLDER);
		if(!directory.exists() && !directory.mkdir())
		{
			throw new RuntimeException("Couldn't create folder " + CSV_FOLDER);
		}
		fileName = new Date().getTime() + ".csv";
		File file = new File(CSV_FOLDER + File.separator + fileName);
		try
		{
			writer = new CSVWriter(new FileWriter(file));
			writer.writeNext(keys);
			writer.flush();
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
	}



}
