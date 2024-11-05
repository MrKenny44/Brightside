package org.model;

import org.model.Cards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Description
 *
 * @author
 * @version 1.0 from 22.10.2024
 */

public class Loadout {

    // start attributes
    private List<Card> drawPile;
    private List<Card> hand;
    private List<Card> discardPile;
    // end attributes


    public Loadout(List<Card> cardSelection) {
        this.hand = new ArrayList<>();
        this.discardPile = new ArrayList<>();
        this.drawPile = cardSelection;
        this.shuffleDrawPile();
        this.drawCards(3);
    }

    // start methods
    public Card chooseCard(int cardNumber) {
        // TODO add your code here
        return null;
    }

    public Loadout shuffleDrawPile() {
        Collections.shuffle(drawPile);
        return this;
    }

    public Loadout drawCards(int howMany) {
        while (howMany > 0) {
            Card draw = drawPile.get(drawPile.size() - 1);
            hand.add(draw);
            //drawPile.remove(draw);
            howMany--;
        }
        return this;
    }

    public Loadout playCard(Card card) {
        discardPile.add(card);
        hand.remove(card);
        return this;
    }

    @Override
    public String toString() {
        return "Loadout{" +
                "drawPile=" + drawPile +
                ", hand=" + hand +
                ", discardPile=" + discardPile +
                '}';
    }


    // end methods
} // end of Loadout

// strg, alt, l