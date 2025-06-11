package org.model.player;

import org.model.match.Loadout;
import org.model.match.Match;
import org.model.player.state.BotState;
import org.model.player.state.DangerState;
import org.model.player.state.WinningState;
import org.model.player.strategy.CardMoveRelation;

import java.util.List;

public class AdaptiveBot implements ComputerPlayer
{

    private int playerID;
    private Loadout loadout;
    private BotState state;

    public AdaptiveBot(int playerID, Loadout loadout)
    {
        this.playerID = playerID;
        this.loadout = loadout;
        this.state = new WinningState();
    }

    public AdaptiveBot(int playerID)
    {
        this.playerID = playerID;
        this.state = new WinningState();
    }

    public AdaptiveBot()
    {
        this.state = new WinningState();
    }

    @Override
    public int getPlayerID()
    {
        return playerID;
    }

    @Override
    public Loadout loadout()
    {
        return loadout;
    }

    @Override
    public void setLoadout(Loadout loadout)
    {
        this.loadout = loadout;
    }

    @Override
    public List<CardMoveRelation> getOptimalMoves(Match match)
    {
        decideState(match);
        return state.strategy().findOptimalMoveSequence(match);
    }

    @Override
    public void setID(int id)
    {
        this.playerID = id;
    }

    private void decideState(Match match)
    {
        //TODO: state entscheiden nach: Kartenarten auf der Hand + Position der anderen Spieler
        //endangered abhängig von anzahl der schiffe in der nähe abhängig von gesamtspielerzahl
        if(botIsEndangered(match))
        {
            state = new DangerState();
        }
        else
        {
            state = new WinningState();
        }
    }

    public BotState state()
    {
        return state;
    }

    private boolean botIsEndangered(Match match)
    {
        return false;
    }
}
