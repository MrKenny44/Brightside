package org.gui.util.botconfig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.model.cards.Card;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.Player;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class BotConfigLoader {

    private static String BOT_FILE = "/botConfig.json";

    List<BotConfigElement> elements;

    public BotConfigLoader() {
        elements = new ArrayList<>();
        loadConfigFile();
    }

    public void loadConfigFile()
    {
        try
                (
                        InputStream inputStream = getClass().getResourceAsStream(BOT_FILE);
                        JsonReader reader
                                = new JsonReader(
                                new InputStreamReader(
                                        Objects.requireNonNull(inputStream),
                                        StandardCharsets.UTF_8));
                )
        {
            JsonElement jsonElement = JsonParser.parseReader(reader);
            JsonObject jsonObject = jsonElement.getAsJsonObject().getAsJsonObject("computerplayers");
            JsonArray closedBots = jsonObject.getAsJsonObject().getAsJsonArray("ClosedBot");
            JsonArray adaptiveBots = jsonObject.getAsJsonObject().getAsJsonArray("AdaptiveBot");
            elements.addAll(readClosedBots(closedBots));
            elements.addAll(readAdaptiveBots(adaptiveBots));
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    private List<BotConfigElement> readClosedBots(JsonArray closedBots)
    {
        Class<? extends ComputerPlayer> botType = ClosedBot.class;
        List<BotConfigElement> elements = new ArrayList<>();
        for (JsonElement element : closedBots)
        {
            String name = element.getAsJsonObject().get("displayName").getAsString();
            String strategy = element.getAsJsonObject().get("strategy").getAsString();
            String description = element.getAsJsonObject().get("strategyDescription").getAsString();
            BotConfigElement bot = new BotConfigElement(botType, name, description, strategy);
            elements.add(bot);
        }
        return elements;
    }

    private List<BotConfigElement> readAdaptiveBots(JsonArray adaptiveBots)
    {
        Class<? extends ComputerPlayer> botType = AdaptiveBot.class;
        List<BotConfigElement> elements = new ArrayList<>();
        for (JsonElement element : adaptiveBots)
        {
            String name = element.getAsJsonObject().get("displayName").getAsString();
            String description = element.getAsJsonObject().get("strategyDescription").getAsString();
            BotConfigElement bot = new BotConfigElement(botType, name, description, null);
            elements.add(bot);
        }
        return elements;
    }

    public List<BotConfigElement> elements()
    {
        return elements;
    }




}
