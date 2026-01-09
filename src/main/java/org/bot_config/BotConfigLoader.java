package org.bot_config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.state_decision.PhaseDriven;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class BotConfigLoader
{

    private static final String BOT_FILE = "/botConfig.json";
    private final List<BotConfigElement> elements;


    public BotConfigLoader()
    {
        elements = new ArrayList<>();
        loadConfigFile();
    }

    public void loadConfigFile()
    {
        try (InputStream inputStream = getClass().getResourceAsStream(BOT_FILE);
             JsonReader reader
                     = new JsonReader(new InputStreamReader(Objects.requireNonNull(inputStream),
                     StandardCharsets.UTF_8)))
        {

            JsonElement jsonElement = JsonParser.parseReader(reader);
            JsonObject computerPlayers
                    = jsonElement.getAsJsonObject().get("computerplayers").getAsJsonObject();

            JsonArray closedBots
                = computerPlayers.getAsJsonArray(ClosedBot.class.getSimpleName());
            JsonArray adaptiveBots
                = computerPlayers.getAsJsonArray(AdaptiveBot.class.getSimpleName());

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
        List<BotConfigElement> configElements = new ArrayList<>();
        for (JsonElement element : closedBots)
        {
            JsonObject obj = element.getAsJsonObject();
            String name = obj.get("displayName").getAsString();
            String description = obj.get("strategyDescription").getAsString();
            String strategy = obj.get("strategy").getAsString();
            String moveSearch = obj.get("moveSearch").getAsString();
            configElements.add(new BotConfigElement(botType,
                    name, description, strategy,
                    moveSearch, null, null));
        }
        return configElements;
    }

    private List<BotConfigElement> readAdaptiveBots(JsonArray adaptiveBots)
    {
        Class<? extends ComputerPlayer> botType = AdaptiveBot.class;
        List<BotConfigElement> configElements = new ArrayList<>();
        for (JsonElement element : adaptiveBots)
        {
            JsonObject obj = element.getAsJsonObject();
            String name = obj.get("displayName").getAsString();
            String description = obj.get("strategyDescription").getAsString();
            String strategy = obj.get("strategy").getAsString();
            String moveSearch = obj.get("moveSearch").getAsString();

            JsonArray stateDeciders = obj.getAsJsonArray("stateDeciders");

            if(!Objects.equals(strategy, PhaseDriven.class.getSimpleName()))
            {
                JsonArray statesArray = obj.getAsJsonArray("states");
                String[] states = new String[statesArray.size()];

                for (int i = 0; i < statesArray.size(); i++)
                {
                    states[i] = statesArray.get(i).getAsString();
                }
                configElements.add(new BotConfigElement(botType,
                    name, description, strategy, moveSearch,  states, stateDeciders));
            }
            else
            {
                configElements.add(new BotConfigElement(botType,
                    name, description, strategy, moveSearch, null, stateDeciders));
            }

        }
        return configElements;
    }

    public List<BotConfigElement> elements()
    {
        return elements;
    }
}
