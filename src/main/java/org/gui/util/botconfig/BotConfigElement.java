package org.gui.util.botconfig;

import org.model.player.AdaptiveBot;
import org.model.player.ClosedBot;
import org.model.player.ComputerPlayer;
import org.model.player.strategy.BotStrategy;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public record BotConfigElement(Class<? extends ComputerPlayer> botType, String displayName,
                               String description, String strategy)
{

    public ComputerPlayer createComputerPlayer(int playerID) {
        try {
            Object botInstance;

            if (this.strategy() != null && !this.strategy().isBlank()) {
                // Strategy dynamisch laden und instanziieren
                Class<?> strategyClass = Class.forName(this.strategy());
                Object strategyInstance = strategyClass.getDeclaredConstructor().newInstance();

                if (!(strategyInstance instanceof BotStrategy)) {
                    throw new IllegalArgumentException("Die Strategy-Klasse implementiert BotStrategy nicht: " + this.strategy());
                }

                // Konstruktor mit (int, BotStrategy) suchen und Bot instanziieren
                Constructor<?> botConstructor = this.botType().getConstructor(int.class, BotStrategy.class);
                botInstance = botConstructor.newInstance(playerID, strategyInstance);

            } else {
                // Konstruktor mit (int) verwenden
                Constructor<?> botConstructor = this.botType().getConstructor(int.class);
                botInstance = botConstructor.newInstance(playerID);
            }

            // Überprüfen, ob es ein ComputerPlayer ist
            if (!(botInstance instanceof ComputerPlayer)) {
                throw new IllegalArgumentException("Die erzeugte Instanz ist kein ComputerPlayer.");
            }

            return (ComputerPlayer) botInstance;

        } catch (Exception e) {
            throw new RuntimeException("Fehler beim Erstellen des ComputerPlayers: " + this.displayName(), e);
        }
    }



    public ComputerPlayer createPlayerFromConfig()
    {
        if (botType == AdaptiveBot.class)
        {
            return createAdaptiveBotFromConfig();
        } else
        {
            return createClosedBotFromConfig();
        }
    }

    public AdaptiveBot createAdaptiveBotFromConfig()
    {
        try
        {
            // 3. Bot-Klasse instanziieren mit Strategy im Konstruktor
            Constructor<?> botConstructor = this.botType().getConstructor(BotStrategy.class);
            Object botInstance = botConstructor.newInstance();

            // 4. Prüfen, ob Bot ein Player ist
            if (!(botInstance instanceof ComputerPlayer)) {
                throw new IllegalArgumentException("Bot-Klasse implementiert ComputerPlayer nicht.");
            }

            return (AdaptiveBot) botInstance;

        } catch (
                 InstantiationException |
                 IllegalAccessException |
                 InvocationTargetException |
                 NoSuchMethodException e)
        {
            throw new RuntimeException("Fehler beim Erstellen des Players aus Konfiguration", e);
        }
    }

    public ClosedBot createClosedBotFromConfig()
    {
        try
        {
            // 1. Strategy-Klasse laden und instanziieren
            Class<?> strategyClass = Class.forName(this.strategy());
            Object strategyInstance = strategyClass.getDeclaredConstructor().newInstance();

            // 2. Prüfen, ob die Klasse das Strategy-Interface implementiert
            if (!(strategyInstance instanceof BotStrategy))
            {
                throw new IllegalArgumentException("Klasse " + this.strategy() + " implementiert Strategy nicht.");
            }

            // 3. Bot-Klasse instanziieren mit Strategy im Konstruktor
            Constructor<?> botConstructor = this.botType().getConstructor(BotStrategy.class);
            Object botInstance = botConstructor.newInstance(strategyInstance);

            // 4. Prüfen, ob Bot ein Player ist
            if (!(botInstance instanceof ComputerPlayer))
            {
                throw new IllegalArgumentException("Bot-Klasse implementiert ComputerPlayer nicht.");
            }

            return (ClosedBot) botInstance;

        } catch (ClassNotFoundException |
                 InstantiationException |
                 IllegalAccessException |
                 InvocationTargetException |
                 NoSuchMethodException e)
        {
            throw new RuntimeException("Fehler beim Erstellen des Players aus Konfiguration", e);
        }
    }

}
