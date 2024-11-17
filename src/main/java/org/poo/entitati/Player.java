package org.poo.entitati;

import lombok.Getter;
import lombok.Setter;
import org.poo.cards.Card;
import org.poo.cards.Hero;

import java.util.ArrayList;

@Getter
public class Player {
    @Setter
    private Hero hero;
    @Setter
    private ArrayList<Deck> decks;
    private Deck currentdeck;
    @Setter
    private ArrayList<Card> hand;
    private int mana;
    @Setter
    private int gamesWon;
    @Setter
    private int gamesPlayed;
    private static final int MAX_ROUND_INCREASE = 10;
    private static final int MAX_HAND_SIZE = 5;
    /**
     * Constructor for the Player class.
     *
     * @param decks          the list of decks available to the player.
     * @param hero           the hero associated with the player.
     * @param currentdeckidx the index of the current deck.
     * @param mana           the initial mana of the player.
     */
    public Player(final ArrayList<Deck> decks, final Hero hero,
                  final int currentdeckidx, final int mana) {
        this.hero = hero;
        this.decks = decks;
        this.currentdeck = decks.get(currentdeckidx);
        this.mana += mana;
        this.gamesWon = 0;
        this.gamesPlayed = 0;
    }

    /**
     * Increases the player's mana based on the round number, up to a maximum of 10.
     *
     * @param roundNumber the current round number.
     */
    public void increaseMana(final int roundNumber) {
        this.mana += Math.min(roundNumber, MAX_ROUND_INCREASE);
    }

    /**
     * Sets the player's mana, capping it at a maximum of 10.
     *
     * @param mana the mana to set.
     */
    public void setMana(final int mana) {
        if (mana <= MAX_ROUND_INCREASE) {
            this.mana += mana;
        } else {
            this.mana = MAX_ROUND_INCREASE;
        }
    }

    /**
     * Adds a card from the player's deck to their hand if there is space in the hand.
     */
    public void takeCard() {
        if (hand == null) {
            hand = new ArrayList<>();
        }
        if (hand.size() <= MAX_HAND_SIZE && !currentdeck.getCards().isEmpty()) {
            hand.add(currentdeck.takeFirstCard());
        }
    }

    /**
     * Decreases the player's mana by a specified amount.
     *
     * @param n the amount of mana to decrease.
     */
    public void decreaseMana(final int n) {
        mana -= n;
    }

    /**
     * Resets the player's hand by clearing all cards.
     */
    public void resetHand() {
        hand = new ArrayList<>();
    }
}
