package org.util;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Pool<T>
{
	List<T> active = new ArrayList<>();
	List<T> inactive = new ArrayList<>();

	public void putActive(T added)
	{
		active.add(added);
	}

	public void putInactive(T added)
	{
		inactive.add(added);
	}

	public void putActiveIfNotPresent(T added)
	{
		if(!inactive.contains(added) && !active.contains(added))
		{
			active.add(added);
		}
	}

	public void putInactiveIfNotPresent(T added)
	{
		if(!inactive.contains(added) && !active.contains(added))
		{
			inactive.add(added);
		}
	}

	public void putActiveIfNoneMatch(Predicate<T> predicate, Supplier<T> supplier)
	{
		if(inactive.stream().noneMatch(predicate) && active.stream().noneMatch(predicate))
		{
			active.add(supplier.get());
		}
	}

	public void putInactiveIfNoneMatch(Predicate<T> predicate, Supplier<T> supplier)
	{
		if(inactive.stream().noneMatch(predicate) && active.stream().noneMatch(predicate))
		{
			inactive.add(supplier.get());
		}
	}

	public void removeActive(T removed)
	{
		active.remove(removed);
	}

	public void removeInactive(T removed)
	{
		inactive.remove(removed);
	}

	public void remove(T removed)
	{
		active.remove(removed);
		inactive.remove(removed);
	}

	public List<T> actives()
	{
		return active;
	}

	public List<T> inactives()
	{
		return inactive;
	}

	public void activate(T activated)
	{
		inactive.remove(activated);
		active.add(activated);
	}

	public void deactivate(T deactivated)
	{
		active.remove(deactivated);
		inactive.add(deactivated);
	}

	public void activateWhere(Predicate<T> predicate)
	{
		for(int i = 0; i < inactive.size(); i++)
		{
			if(predicate.test(inactive.get(i)))
			{
				var activated = inactive.remove(i);
				active.add(activated);
				i--;
			}
		}
	}

	public void deactivateWhere(Predicate<T> predicate)
	{
		for(int i = 0; i < active.size(); i++)
		{
			if(predicate.test(active.get(i)))
			{
				var deactivated = active.remove(i);
				inactive.add(deactivated);
				i--;
			}
		}
	}
}
