package org.saveload;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import org.de_serialization.PolymorphicDeSerializer;
import org.model.board.Board;
import org.model.match.Match;
import org.model.board.RockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state_decision.StateDecider;
import org.model.player.strategy.BotStrategy;

// TODO: After unifying persistence classes, edit javadoc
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

	/**
	 * Dateikennung der json Datei der automatischen Speicherung.
	 */
	String SAVE_SLOT_AUTO = "autosave.json";

	/**
	 * Dateikennung für json Datei der Speicherung für Entwicklungszwecke.
	 */
	String SAVE_SLOT_DEV = "saveSlotDev.json";

	/**
	 * Ort, an denen sich die mit den Save-Slots verbundenen Speicherdateien befinden.
	 */
	String SAVE_FOLDER = "src/savefiles";

	boolean saveSlot(SaveSlot slot, Match match);

	boolean saveSlot(String identifier, Match match);

	Match loadSlot(String identifier);

	boolean deleteSlot(String identifier);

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

	boolean saveFile(String identifier, Match match);

	Match loadFile(String identifier);

	boolean deleteFile(String identifier);
}
