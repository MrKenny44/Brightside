package org.model.player;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.ForwardOne;
import org.model.cards.Steer;
import org.model.match.Match;
import org.model.match.Setup;
import org.model.player.state.BotState;
import org.model.player.state.WinningState;
import org.model.player.strategy.MatchSimulation;
import org.model.player.strategy.SimulationSzenario;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

public class AdaptiveBotTest {

    AdaptiveBot bot;
    MatchSimulation matchSimulation;

    @BeforeEach
    void setUp()
    {
        bot = new AdaptiveBot(1000);
        List<ComputerPlayer> players = new ArrayList<>();
        players.add(bot);
        Match match = new Setup()
                .withHumanPlayers(1)
                .withComputerPlayers(players)
                .withStartingPlayer(bot)
                .build()
                .getMatch();
        matchSimulation = new MatchSimulation();
        matchSimulation.createSimulation(match);
    }

    @Test
    void when_current_player_is_most_progressed_the_state_is_winningState()
    {
        BotState expected = new WinningState();
        bot.getOptimalMoves(matchSimulation.getSimulation());
        assertEquals(expected.getClass(), bot.state().getClass());
    }

    @Test
    void when_current_player_is_surrounded_by_other_players_the_state_is_dangerState()
    {
        MatchSimulation previousSim = new SimulationSzenario(2, new ForwardOne())
                .withShipCloseBy(0,1)
                .withMineCloseBy(0,-1)
                .build();
    }





}
