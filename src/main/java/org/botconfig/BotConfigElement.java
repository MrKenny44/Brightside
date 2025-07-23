package org.botconfig;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.model.player.ComputerPlayer;
import org.model.player.stateDecision.PhaseDriven;
import org.model.player.stateDecision.StateDecider;
import org.model.player.strategy.BotStrategy;
import org.model.player.state.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

public record BotConfigElement(Class<? extends ComputerPlayer> botType,
                               String displayName,
                               String description,
                               String strategy,
                               String[] states,
                               JsonArray phases)
{

    public ComputerPlayer createComputerPlayer()
    {
        try
        {
            Object botInstance;

            if (this.strategy() == null || this.strategy().isBlank())
            {
                throw new IllegalArgumentException("No strategy specified for bot: "
                        + this.displayName());
            }

            if (botType.getSimpleName().equals("ClosedBot"))
            {
                botInstance = createClosedInstance();
            }
            else if (botType.getSimpleName().equals("AdaptiveBot"))
            {
                botInstance = createAdaptiveInstance();
            }
            else
            {
                throw new IllegalArgumentException("Unknown bot type: " + botType);
            }

            ((ComputerPlayer) botInstance).setName(this.displayName());
            return (ComputerPlayer) botInstance;

        }
        catch (Exception e)
        {
            throw new RuntimeException("Error while creating ComputerPlayer: "
                    + this.displayName(), e);
        }
    }

    Object createClosedInstance() throws
            ClassNotFoundException,
            NoSuchMethodException,
            InvocationTargetException,
            InstantiationException,
            IllegalAccessException
    {
        Object botInstance;
        Class<?> strategyClass = Class.forName(this.strategy());
        Object strategyInstance = strategyClass.getDeclaredConstructor().newInstance();

        if (!(strategyInstance instanceof BotStrategy))
        {
            throw new IllegalArgumentException("Strategy is not instance of BotStrategy");
        }

        BotStrategy botStrategy = (BotStrategy) strategyInstance;

        Constructor<? extends ComputerPlayer> constructor
                = botType.getConstructor(BotStrategy.class);
        botInstance = constructor.newInstance(botStrategy);
        return botInstance;
    }

    Object createAdaptiveInstance() throws
            ClassNotFoundException,
            NoSuchMethodException,
            InvocationTargetException,
            InstantiationException,
            IllegalAccessException
    {
        Object botInstance;
        List<BotState> stateList = new ArrayList<>();
        for (String stateClassName : this.states())
        {
            Class<?> stateClass = Class.forName(stateClassName);
            Object stateInstance = stateClass.getDeclaredConstructor().newInstance();
            if (!(stateInstance instanceof BotState))
            {
                throw new IllegalArgumentException(
                        "State is not instance of State interface");
            }
            stateList.add((BotState) stateInstance);
        }

        Class<?> deciderClass = Class.forName(this.strategy());
        Constructor<?> deciderConstructor = deciderClass.getConstructor(List.class);
        Object stateDecider;
        if(deciderClass.equals(PhaseDriven.class))
        {
            stateDecider = constructPhaseDriven(deciderConstructor);
        }
        else
        {
            stateDecider = deciderConstructor.newInstance(stateList);
        }

        if (!(stateDecider instanceof StateDecider))
        {
            throw new IllegalArgumentException("Strategy is not instance of StateDecider");
        }

        StateDecider decider = (StateDecider) stateDecider;

        Constructor<? extends ComputerPlayer> constructor
                = botType.getConstructor(StateDecider.class);
        botInstance = constructor.newInstance(decider);
        return botInstance;
    }

    Object constructPhaseDriven(Constructor<?> deciderConstructor) throws
            ClassNotFoundException,
            NoSuchMethodException,
            InvocationTargetException,
            InstantiationException,
            IllegalAccessException
    {
        List<StateDecider> phaseDecisions = new ArrayList<>();
        for (JsonElement element : this.phases())
        {
            JsonObject jsonObject = element.getAsJsonObject();
            String phaseStrategy = jsonObject.get("strategy").getAsString();
            if(phaseStrategy.equals("PhaseDriven"))
            {
                throw new IllegalArgumentException("PhaseDriven can not be nested.");
            }
            JsonArray phaseStates = jsonObject.get("states").getAsJsonArray();
            List<BotState> phaseStateList = new ArrayList<>();
            for (JsonElement stateElement : phaseStates)
            {
                String stateName = stateElement.getAsString();
                Class<?> stateClass = Class.forName(stateName);
                Object stateInstance = stateClass.getDeclaredConstructor().newInstance();
                if (!(stateInstance instanceof BotState))
                {
                    throw new IllegalArgumentException(
                            "State is not instance of State interface");
                }
                phaseStateList.add((BotState) stateInstance);
            }
            Class<?> phaseClass = Class.forName(phaseStrategy);
            Constructor<?> phaseConstructor = phaseClass.getConstructor(List.class);
            Object phaseDecision = phaseConstructor.newInstance(phaseStateList);
            phaseDecisions.add((StateDecider) phaseDecision);
        }
        return deciderConstructor.newInstance(phaseDecisions);
    }

}

