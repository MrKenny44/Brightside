package org.de_serialization;

import com.google.gson.*;
import org.model.board.Board;
import org.model.board.RockSpawner;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state_decision.StateDecider;
import org.model.player.strategy.BotStrategy;
import org.model.player.strategy.move_search.MoveSearch;
import org.online.CommandForClient;
import org.online.CommandForHost;

import java.io.Reader;
import java.util.Optional;

public class DeSerializer
{
	private final Gson gson
		= new GsonBuilder()
				.enableComplexMapKeySerialization()
				.registerTypeAdapter(Optional.class, new OptionalDeSerializer<>())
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
				.registerTypeAdapter(MoveSearch.class, new PolymorphicDeSerializer<MoveSearch>())
				.registerTypeAdapter(CommandForHost.class,
						new PolymorphicDeSerializer<CommandForHost>())
				.registerTypeAdapter(CommandForClient.class,
						new PolymorphicDeSerializer<CommandForClient>())
				.create();

	public <T> String serializeAndIncludeHash(T object, Class<T> clazz)
	{
		var json = gson.toJson(object, clazz);
		JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
		SHA256 sha256 = new SHA256();
		jsonObject.addProperty("hash", sha256.encodeText(json));
		return gson.toJson(jsonObject);
	}

	public <T> String serialize(T object, Class<T> clazz)
	{
		return gson.toJson(object, clazz);
	}

	public <T> T deserialize(Reader reader, Class<T> clazz)
	{
		return gson.fromJson(JsonParser.parseReader(reader), clazz);
	}

	public <T> T deserialize(JsonElement jsonElement, Class<T> clazz)
	{
		return gson.fromJson(jsonElement, clazz);
	}

	public <T> T deserialize(String json, Class<T> clazz)
	{
		return gson.fromJson(json, clazz);
	}
}
