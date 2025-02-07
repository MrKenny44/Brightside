package org.controller;

import org.model.Match;
import org.saveload.Persistence;

public interface SaverLoader {

    public boolean saveMatch(Persistence repo, String matchIdentification);

    public Match loadMatch(Persistence repo, String matchIdentification);


}
