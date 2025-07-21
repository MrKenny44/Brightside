package org.botconfig;

import org.model.player.ComputerPlayer;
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
                               String[] states)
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
        Object stateDecider = deciderConstructor.newInstance(stateList);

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

}

