package org.model.match;

import org.model.cards.*;

import java.util.*;

public class Loadout
{

	private List<Card> drawPile;
	private List<Card> hand;
	private List<Card> discardPile;

	public Loadout(List<Card> startingLoadout)
	{
		this.hand = new ArrayList<>();
		this.discardPile = new ArrayList<>();
		this.drawPile = new ArrayList<>(startingLoadout);
		this.shuffleDrawPile();
		this.drawCards(Math.min(startingLoadout.size(), Setup.STARTING_HAND_SIZE));
	}

	static Loadout withTestHand(Card... cardsOnHand)
	{
		var testLoadout = new Loadout(new ArrayList<>());
		testLoadout.setHand(new ArrayList<>(Arrays.asList(cardsOnHand)));
		return testLoadout;
	}

	public Card chooseCard(int cardNumber)
	{
		if(hand.isEmpty() || cardNumber < 0 || cardNumber >= hand.size())
		{
			throw new IllegalArgumentException("Invalid card number");
		}
		else
		{
			return hand.get(cardNumber);
		}
	}

	public void shuffleDrawPile()
	{
		Collections.shuffle(drawPile);
	}

	public Loadout drawCards(int howMany)
	{
		if(howMany <= 0 || (drawPile.isEmpty() && discardPile.isEmpty()))
		{
			return this;
		}

		if(drawPile.isEmpty())
		{
			resetPiles();
		}

		Card draw = drawPile.getLast();
		hand.add(draw);
		drawPile.remove(draw);
		howMany--;

		return drawCards(howMany);
	}

	private void resetPiles()
	{
		drawPile = discardPile;
		discardPile = new ArrayList<>();
		shuffleDrawPile();
	}

	public List<Card> getDrawPile()
	{
		return drawPile;
	}

	public List<Card> getDiscardPile()
	{
		return discardPile;
	}

	public List<Card> hand()
	{
		return hand;
	}

	void setDrawPile(List<Card> drawPile)
	{
		this.drawPile = drawPile;
	}

	void setHand(List<Card> hand)
	{
		this.hand = hand;
	}

	void setDiscardPile(List<Card> discardPile)
	{
		this.discardPile = discardPile;
	}

	public void discardFromHand(Card card)
	{
		if(hand.remove(card) || removeEquivalentCardFromHand(card))
		{
			discardPile.add(card);
		}
	}

	private boolean removeEquivalentCardFromHand(Card card)
	{
		var equivalentFound = sameCardOnHand(card);
		if(equivalentFound.isPresent())
		{
			hand.remove(equivalentFound.get());
			return true;
		}
		else
		{
			return false;
		}
	}

	private Optional<Card> sameCardOnHand(Card searched)
	{
		return hand.stream()
			.filter(searched::isSameCardAs)
			.findAny();
	}

	public int handSize()
	{
		return hand.size();
	}

	public boolean isHolding(Card card)
	{
		return hand.contains(card) || hand.stream().anyMatch(card::isSameCardAs);
	}
}
