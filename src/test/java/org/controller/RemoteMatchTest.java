package org.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.fail;


class RemoteMatchTest
{
    @Test
    void HostMatchController_can_be_instantiated()
    {
        MatchProxy host = new HostMatchController();
        try(host)
        {

        }
        catch (Exception _)
        {
            fail();
        }
    }

}
