package org.model.board;

public class Transcript
{

	StringBuilder transcriptText;

	Transcript()
	{
		this.transcriptText = new StringBuilder();
	}

	public Transcript appendLine(String line)
	{
		transcriptText.append(line).append("\n");
		return this;
	}

	boolean isEmpty()
	{
		return transcriptText.isEmpty();
	}

	@Override
	public String toString()
	{
		return transcriptText.toString();
	}

}
