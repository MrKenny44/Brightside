package org.de_serialization;

import com.google.gson.*;
import org.model.board.Board;
import org.model.board.RockSpawner;
import org.model.board.stats.BoardStatistics;
import org.model.cards.Card;
import org.model.entities.Entity;
import org.model.match.Match;
import org.model.player.Player;
import org.model.player.state.BotState;
import org.model.player.state_decision.StateDecider;
import org.model.player.strategy.BotStrategy;
import org.online.CommandToMakeMove;

public class DeSerializer
{
	private final Gson gson
		= new GsonBuilder()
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
				.registerTypeAdapter(BoardStatistics.class,
					new PolymorphicDeSerializer<BoardStatistics>())
				.create();

	/**
	 * Umwandlung von Match in Json
	 *
	 * @param match - soll serialisiert werden
	 * @return Json String vom Match
	 */
	public String serialize(Match match)
	{
		String json = gson.toJson(match, Match.class);
		JsonObject jsonObject = JsonParser.parseString(json).getAsJsonObject();
		SHA256 sha256 = new SHA256();
		jsonObject.addProperty("hash", sha256.encodeText(json));
		return gson.toJson(jsonObject);
	}

	public String serialize(CommandToMakeMove command)
	{
		return gson.toJson(command, CommandToMakeMove.class);
	}

	public <T> T deserialize(JsonElement jsonElement, Class<T> clazz)
	{
		return gson.fromJson(jsonElement, clazz);
	}

	public <T> T deserialize(String json, Class<T> clazz)
	{
		return gson.fromJson(json, clazz);
	}

	/*public Match deserialize(JsonElement jsonElement)
	{
		return gson.fromJson(jsonElement, Match.class);
	}

	public Match deserialize(String json)
	{
		return gson.fromJson(json, Match.class);
	}*/
}
