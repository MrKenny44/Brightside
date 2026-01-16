package org.bot_config;

import org.model.player.state.*;
import org.model.player.state_decision.*;
import org.model.player.strategy.MaximizeGain;
import org.model.player.strategy.MaximizePain;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.move_search.MoveSearch;
import org.model.player.strategy.move_search.move_tree.MoveTreeBuilder;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/**<p>Diese Klasse dient der Registrierung von allen auswählbaren {@link BotStrategy}),
 * {@link StateDecider}),  {@link BotState} und {@link MoveSearch} der Computergegner.
 * Das ermöglicht eine Zuordnung der Bot-Beschreibungen aus der botConfig.json
 * zu den tatsächlichen Implementierungen.</p>
 *
 * <p>Sämtliche neue Implementierungen müssen in dieser Registry hinzugefügt werden.</p>
 *
 */
public class BotRegistry
{
	private BotRegistry()
	{}

	public static final Map<String, Supplier<BotStrategy>> STRATEGY_FACTORIES = Map.of(
		"MaximizeGain", MaximizeGain::new,
		"MaximizePain", MaximizePain::new
	);

	public static final Map<String, Function<List<BotState>, StateDecider>> DECIDER_FACTORIES
		= Map.of(
		"TurnBasedSwitching", TurnBasedSwitching::new,
		"CardSensitive", CardSensitive::new,
		"VicinitySensitive", VicinitySensitive::new,
		"VicinityAndCardSensitive", VicinityAndCardSensitive::new,
		"WaitForOpportunity", WaitForOpportunity::new,
		"Dummy", Dummy::new
	);

	public static final Map<String, Supplier<BotState>> STATE_FACTORIES = Map.of(
		"GainState", GainState::new,
		"PainState", PainState::new,
		"WaitingState", WaitingState::new
	);

	public static final Map<String, Supplier<MoveSearch>> MOVE_SEARCH_FACTORIES = Map.of(
		"DefaultMoveTree", () ->
			new MoveTreeBuilder()
				.withMaxSequentialMoves(7)
				.withMinimumScore(-10)
				.withAdaptiveMinScoreFactor(1.0)
				.withDecisionThreshold(1)
				.withTimeoutAfter(10)
				.build()
	);

}
