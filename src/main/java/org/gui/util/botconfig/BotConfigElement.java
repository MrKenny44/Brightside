package org.gui.util.botconfig;

import org.model.player.ComputerPlayer;
import org.model.player.strategy.BotStrategy;

import java.lang.reflect.Constructor;


public record BotConfigElement(Class<? extends ComputerPlayer> botType, String displayName,
                               String description, String strategy)
{

    public ComputerPlayer createComputerPlayer()
    {
        try
        {
            Object botInstance;

            if (this.strategy() != null && !this.strategy().isBlank())
            {
                Class<?> strategyClass = Class.forName(this.strategy());
                Object strategyInstance = strategyClass.getDeclaredConstructor().newInstance();

                if (!(strategyInstance instanceof BotStrategy))
                {
                    throw new IllegalArgumentException(
                            "Die Strategy-Klasse implementiert BotStrategy nicht: "
                                    + this.strategy());
                }

                Constructor<?> botConstructor
                        = this.botType().getConstructor(BotStrategy.class);
                botInstance = botConstructor.newInstance(strategyInstance);

            }
            else
            {
                Constructor<?> botConstructor = this.botType().getConstructor();
                botInstance = botConstructor.newInstance();
            }

            if (!(botInstance instanceof ComputerPlayer))
            {
                throw new IllegalArgumentException("Die erzeugte Instanz ist kein ComputerPlayer.");
            }

            return (ComputerPlayer) botInstance;

        }
        catch (Exception e)
        {
            throw new RuntimeException("Fehler beim Erstellen des ComputerPlayers: "
                    + this.displayName(), e);
        }
    }


}
