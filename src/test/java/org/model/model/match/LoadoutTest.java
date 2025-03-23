package org.model.model.match;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.model.cards.*;
import org.model.match.Loadout;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadoutTest {

    Loadout loadoutInit;
    List<Card> cards;

    @BeforeEach
    void setUp() {

        cards = new ArrayList<>();
        cards.add(new Ram());
        cards.add(new Hook());
        cards.add(new Maneuver());
        cards.add(new BroadsideLeft());
        cards.add(new BroadsideRight());
        cards.add(new Steer());
        cards.add(new ForwardOne());

        loadoutInit = new Loadout(cards);
    }

    @Test
    void test_init_loadout() {
        assertNotNull(loadoutInit.getDrawPile());
        assertNotNull(loadoutInit.getHand());
        assertNotNull(loadoutInit.getDiscardPile());
    }

    @Test
    void cards_should_go_to_hand_after_init() {
        assertEquals(3, loadoutInit.getHand().size());
        assertEquals(4, loadoutInit.getDrawPile().size());
        assertEquals(0, loadoutInit.getDiscardPile().size());
    }

    @Test
    void drawCards_with_neg_values_should_not_change_hand_size() {
        loadoutInit.drawCards(-1);
        assertEquals(3, loadoutInit.getHand().size());
    }

    @Test
    void drawCards_should_increase_hand_size(){
        loadoutInit.drawCards(2);
        assertEquals(5, loadoutInit.getHand().size());
        assertEquals(2, loadoutInit.getDrawPile().size());
        assertEquals(0, loadoutInit.getDiscardPile().size());
    }


    @Test
    void when_drawpile_is_empty_discard_pile_should_become_the_new_drawpile() {
        loadoutInit.setDrawPile(new ArrayList<>());
        loadoutInit.setDiscardPile(cards);
        loadoutInit.setHand(new ArrayList<>());
        loadoutInit.drawCards(2);
        assertEquals(5, loadoutInit.getDrawPile().size());
        assertEquals(0, loadoutInit.getDiscardPile().size());
        assertEquals(2, loadoutInit.getHand().size());

    }

    @Test
    void played_card_should_be_given_to_discard_pile() {
        Card c = loadoutInit.chooseCard(0);
        loadoutInit.playCard(c);
        assertEquals(c, loadoutInit.getDiscardPile().getLast());
        assertEquals(2, loadoutInit.getHand().size());
        assertEquals(1, loadoutInit.getDiscardPile().size());
        assertEquals(4, loadoutInit.getDrawPile().size());
        assertFalse(loadoutInit.getHand().remove(c));
    }

    @Test
    void choosing_card_out_of_bounds_return_null() {
        assertNull(loadoutInit.chooseCard(loadoutInit.getHand().size()));
        assertNull(loadoutInit.chooseCard(-1));
        loadoutInit.setHand(new ArrayList<>());
        assertNull(loadoutInit.chooseCard(1));
    }

}