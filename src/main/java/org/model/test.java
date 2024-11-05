package org.model;

import org.model.Cards.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class test {
    public static void main(String[] args) {
        ArrayList<Player> players = new ArrayList<>();

        List<Card> cardList = Arrays.asList(new BroadsideCard(),new ForwardCard(),new HookCard(),new LayMinesCard(),new ManeuverCard(), new RamCard(), new SteerCard());

        Loadout loadout = new Loadout(cardList);
        players.add(new Player(1, loadout));
        players.add(new Player(2, loadout));
        players.add(new Player(3, loadout));
        players.add(new Player(4, loadout));
        Match m1 = new Match(null, players);
        System.out.println("current player: " + m1.getCurrentPlayer().getPlayerID());
        //System.out.println("current loadout: " + m1.getCurrentPlayer().getLoadout());
    }
}