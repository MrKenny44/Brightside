package org.controller;

import org.junit.jupiter.api.Test;
import org.model.board.InactiveRockSpawner;
import org.model.match.Match;
import org.model.match.Setup;

import static org.junit.jupiter.api.Assertions.fail;


class RemoteMatchTest
{
    @Test
    void a_host_match_controller_can_be_instantiated()
    {
        MatchProxy host = new HostMatchController(match());
        try(host)
        {
        }
        catch (Exception _)
        {
            fail();
        }
    }

    private Match match()
    {
        return new Setup()
                .withBoard(5,10)
                .withHumanPlayers(2)
                .withRockSpawner(new InactiveRockSpawner())
                .build();
    }
}
