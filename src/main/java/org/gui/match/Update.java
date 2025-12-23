package org.gui.match;

import java.util.List;

public interface Update
{
	void updateAll();

	static void updateAll(List<Update> children)
	{
		for(var child : children)
		{
			child.updateAll();
		}
	}
}
