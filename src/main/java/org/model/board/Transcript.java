package org.model.board;

public class Transcript
{

	StringBuilder transcript;

	Transcript()
	{
		this.transcript = new StringBuilder();
	}

	public Transcript appendLine(String line)
	{
		transcript.append(line).append("\n");
		return this;
	}

	boolean isEmpty()
	{
		return transcript.isEmpty();
	}

	@Override
	public String toString()
	{
		return transcript.toString();
	}

}
