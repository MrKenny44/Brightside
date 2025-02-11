package org.controller;

import org.model.matchConfig.Match;
import org.saveload.Persistence;
import org.util.T2;

public class MenuController {

    public MatchController loadMatch(Persistence repo, String matchIdentification)
    {
        Match match = repo.load(matchIdentification);
        return new MatchController(match);
    }

}


