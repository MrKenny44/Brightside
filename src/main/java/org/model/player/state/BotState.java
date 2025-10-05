package org.model.player.state;

import org.model.player.strategy.BotStrategy;

/**
 * <p>BotState beschreibt einen aktuellen Zustand eines Computergegners. Das in diesen Zustand
 * eingebettete Verhaltensmuster ({@link BotStrategy}) entspricht dabei dem Verhalten, welches
 * ein Computergegner bei ausgewähltem Zustand verfolgt.</p>
 *
 * <p>Dieses Interface verwendet das <strong>State Entwurfsmuster</strong>. Klassen sind mögliche
 * Zustände, die von Computergegnern angenommen werden können.</p>
 */
public interface BotState
{
	/**
	 *
	 * @return Zu verfolgende Strategie des States
	 */
    BotStrategy strategy();
}
