package org.poo.entitati;

import lombok.Getter;
import lombok.Setter;
import org.poo.cards.Card;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

/**
 * The Deck class represents a collection of cards with functionality
 * to shuffle, set, and retrieve cards.
 */
@Getter
public final class Deck {

    private ArrayList<Card> cards;
    @Setter
    private ArrayList<Card> initialCards;

    /**
     * Sets the deck's cards, ensuring deep copies of each card are added.
     *
     * @param cards the list of cards to set
     */
    public void setCards(final ArrayList<Card> cards) {
        this.cards = new ArrayList<>();
        for (final Card card : cards) {
            this.cards.add(new Card(card));
        }
    }

    /**
     * Sets the initial set of cards.
     *
     * @param cards the list of initial cards
     */
    public void setInitialCards(final ArrayList<Card> newCards) {
        this.initialCards = new ArrayList<>(newCards);
    }

    /**
     * Shuffles the deck using a specified seed for randomness.
     *
     * @param seed the seed for shuffling
     */
    public void shuffleDeck(final int seed) {
        Collections.shuffle(cards, new Random(seed));
    }

    /**
     * Retrieves and removes the first card from the deck.
     *
     * @return the first card, or null if the deck is empty
     */
    public Card takeFirstCard() {
        if (cards == null) {
            System.out.println("Cards list is null.");
            return null;
        }
        if (cards.isEmpty()) {
            System.out.println("No more cards available.");
            return null;
        }
        return cards.remove(0);
    }
}
