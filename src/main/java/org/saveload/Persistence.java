package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.model.board.Board;
import org.model.board.stats.BoardStatistics;
import org.model.match.Match;
import org.model.board.RockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.stateDecision.StateDecider;
import org.model.player.strategy.BotStrategy;

import java.util.Optional;


/**
 * <p>Dieses Interface wird zur Implementierung von persistenten Speicherungstechniken für die
 * {@link Match} Speicherung verwendet.</p>
 *
 * <p>Dieses Interface ist Teil des <strong>Dependency Injection Entwurfsmusters</strong>:
 * Methodenaufrufe des Clients zum Laden und Speichern geschehen durch Injektion eines beliebigen
 * Objekts, das dieses Interface implementiert. Somit ist das Speichern und Laden nicht an die
 * eigentliche Implementierung dieser Funktionen gekoppelt und kann durch beliebige Konfigurationen
 * umgesetzt werden.</p>
 *
 * <p>Zur Veranschaulichung sind hier zwei konkrete Klassen implementiert: <br>
 * {@link SlotSave} - Speichern und Laden aus voreingestellten Speicherslots <br>
 * {@link FileSave} - Speichern und Laden aus einer externen Datei</p>
 */
public interface Persistence
{

	boolean save(String identifier, Match match);

	Match load(String identifier);

	/**
	 * @return GSON-Objekt für das Handling von JSON-Speicherdateien
	 */
	default Gson getGson()
	{
		return new GsonBuilder()
				.enableComplexMapKeySerialization()
				.setPrettyPrinting()
				.registerTypeAdapter(Card.class, new PolymorphicDeSerializer<Card>())
				.registerTypeAdapter(Entity.class, new PolymorphicDeSerializer<Entity>())
				.registerTypeAdapter(RockSpawner.class, new PolymorphicDeSerializer<RockSpawner>())
				.registerTypeAdapter(Board.class,
						new PolymorphicDeSerializer<Board>())
				.registerTypeAdapter(Player.class, new PolymorphicDeSerializer<Player>())
				.registerTypeAdapter(BotStrategy.class, new PolymorphicDeSerializer<BotStrategy>())
				.registerTypeAdapter(BotState.class, new PolymorphicDeSerializer<BotState>())
				.registerTypeAdapter(StateDecider.class,
						new PolymorphicDeSerializer<StateDecider>())
				.create();
	}
}
