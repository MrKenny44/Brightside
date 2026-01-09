package org.bot_config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.state_decision.PhaseDriven;
import org.model.player.state_decision.StateDecider;
import org.model.player.strategy.BotStrategy;
import org.model.player.state.*;
import org.model.player.strategy.move_search.MoveSearch;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public record BotConfigElement(
    Class<? extends ComputerPlayer> botType,
    String displayName,
    String description,
    String strategy,
    String moveSearch,
    String[] states,
    JsonArray phases
)
{

    public ComputerPlayer createComputerPlayer()
    {
        try
        {
            ComputerPlayer botInstance;

            if (this.strategy() == null || this.strategy().isBlank())
            {
                throw new IllegalArgumentException("No strategy specified for bot: "
                        + this.displayName());
            }

            if (botType.isAssignableFrom(ClosedBot.class))
            {
                botInstance = createClosedInstance();
            }
            else if (botType.isAssignableFrom(AdaptiveBot.class))
            {
                botInstance = createAdaptiveInstance();
            }
            else
            {
                throw new IllegalArgumentException("Unknown bot type: " + botType
                    + ". May not be registered in BotRegistry");
            }

            botInstance.setName(this.displayName());
            return botInstance;

        }
        catch (Exception e)
        {
            throw new RuntimeException("Error while creating ComputerPlayer: "
                    + this.displayName(), e);
        }
    }


    ClosedBot createClosedInstance()
    {
        Supplier<BotStrategy> strategyFactory
            = BotRegistry.STRATEGY_FACTORIES.get(this.strategy());

        if (strategyFactory == null)
        {
            throw new IllegalArgumentException("Unknown strategy: " + strategy
                + ". Might not be registered in BotRegistry");
        }

        BotStrategy botStrategy = strategyFactory.get();
        MoveSearch moveSearch = createMoveSearch();

        return new ClosedBot(botStrategy, moveSearch);
    }

    AdaptiveBot createAdaptiveInstance()
    {
        List<BotState> stateList = new ArrayList<>();
        if (this.states() != null)
        {
            for (String stateKey : this.states())
            {
                Supplier<BotState> stateFactory = BotRegistry.STATE_FACTORIES.get(stateKey);
                if (stateFactory == null)
                {
                    throw new IllegalArgumentException("Unknown state: " + stateKey
                        + ". May not be registered in BotRegistry");
                }
                stateList.add(stateFactory.get());
            }
        }

        StateDecider stateDecider;
        if (this.strategy().equals(PhaseDriven.class.getSimpleName()))
        {
            stateDecider = constructPhaseDriven();
        }
        else
        {
            Function<List<BotState>, StateDecider> factory
                = BotRegistry.DECIDER_FACTORIES.get(this.strategy());
            if (factory == null)
            {
                throw new IllegalArgumentException("Unknown decider: " + this.strategy()
                    + ". Might not be registered in BotRegistry");
            }
            stateDecider = factory.apply(stateList);
        }

        try
        {
            return new AdaptiveBot(stateDecider, createMoveSearch());
        }
        catch (Exception e)
        {
            throw new RuntimeException(e);
        }
    }

    StateDecider constructPhaseDriven()
    {
        List<StateDecider> phaseDecisions = new ArrayList<>();
        for (JsonElement element : this.phases())
        {
            JsonObject obj = element.getAsJsonObject();
            String deciderKey = obj.get("strategy").getAsString();
            if (deciderKey.equals(PhaseDriven.class.getSimpleName()))
            {
                throw new IllegalArgumentException("This instance cannot be nested.");
            }

            List<BotState> states = new ArrayList<>();
            for (JsonElement stateElem : obj.getAsJsonArray("states"))
            {
                String stateKey = stateElem.getAsString();
                Supplier<BotState> stateFactory = BotRegistry.STATE_FACTORIES.get(stateKey);
                if (stateFactory == null)
                {
                    throw new IllegalArgumentException("Unknown state: " + stateKey
                        + ". Might not be registered in BotRegistry");
                }
                states.add(stateFactory.get());
            }

            Function<List<BotState>, StateDecider> deciderFactory
                = BotRegistry.DECIDER_FACTORIES.get(deciderKey);
            if (deciderFactory == null)
            {
                throw new IllegalArgumentException("Unknown decider: " + deciderKey
                    + ". Might not be registered in BotRegistry");
            }

            phaseDecisions.add(deciderFactory.apply(states));
        }
        return new PhaseDriven(phaseDecisions);
    }

    private MoveSearch createMoveSearch()
    {
        Supplier<MoveSearch> factory = BotRegistry.MOVE_SEARCH_FACTORIES.get(this.moveSearch());

        if (factory == null)
        {
            throw new IllegalArgumentException(
                "Unknown MoveSearch: " + moveSearch + ". Might not be registered in BotRegistry"
            );
        }

        return factory.get();
    }

}

