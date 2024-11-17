package org.poo.cards;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;

@Getter
public class Card {
    @Setter
    private int mana;
    @Setter
    private int health;
    @Setter
    private int attackDamage;
    @Setter
    private String description;
    @Setter
    private ArrayList<String> colors;
    @Setter
    private boolean frozen;
    @Setter
    private boolean usedSpecial;
    @Setter
    private boolean usedCard;
    @Setter
    private String name;
    private static final int BACK_ROW_PLAYER_2 = 0;
    private static final int FRONT_ROW_PLAYER_2 = 1;
    private static final int FRONT_ROW_PLAYER_1 = 2;
    private static final int BACK_ROW_PLAYER_1 = 3;

    /**
     * Sets the card to a frozen state.
     */
    public final void setFrozen() {
        this.frozen = true;
    }

    /**
     * Constructor for creating a Card instance.
     *
     * @param mana         the mana cost of the card
     * @param health       the health value of the card
     * @param attackDamage the attack damage of the card
     * @param description  the card description
     * @param colors       the card colors
     * @param name         the card name
     */
    public Card(final int mana, final int health, final int attackDamage,
                final String description, final ArrayList<String> colors,
                final String name) {
        this.mana = mana;
        this.health = health;
        this.attackDamage = attackDamage;
        this.description = description;
        this.colors = colors;
        this.name = name;
    }

    /**
     * Copy constructor for Card.
     *
     * @param other another Card object
     */
    public Card(final Card other) {
        this.mana = other.mana;
        this.health = other.health;
        this.attackDamage = other.attackDamage;
        this.description = other.description;
        this.colors = other.colors;
        this.frozen = other.frozen;
        this.usedSpecial = other.usedSpecial;
        this.usedCard = other.usedCard;
        this.name = other.name;
    }

    /**
     * Checks if the card is a tank type.
     *
     * @return true if the card is a tank, false otherwise
     */
    public boolean isTank() {
        return name.equals("Goliath") || name.equals("Warden");
    }

    /**
     * Checks if the card is placed in the front row.
     *
     * @return true if placed in the front row, false otherwise
     */
    public boolean isPlacedFront() {
        return name.equals("Goliath") || name.equals("Warden")
                || name.equals("The Ripper") || name.equals("Miraj");
    }

    /**
     * Unfreezes the card.
     */
    public final void unFreeze() {
        this.frozen = false;
    }

    /**
     * Marks the card as unused.
     */
    public final void unUseCard() {
        this.usedCard = false;
    }

    /**
     * Marks the card as used.
     */
    public final void setUsedCard() {
        this.usedCard = true;
    }

    /**
     * Reduces the card's health by a given damage value.
     *
     * @param damage the damage to be inflicted
     */
    public final void takeDamage(final int damage) {
        this.health -= damage;
    }

    /**
     * Checks if the card is a Disciple type.
     *
     * @return true if the card is a Disciple, false otherwise
     */
    public boolean isDisciple() {
        return name.equals("Disciple");
    }

    /**
     * Checks if the card is The Cursed One.
     *
     * @return true if the card is The Cursed One, false otherwise
     */
    public boolean isTheCursedOne() {
        return name.equals("The Cursed One");
    }

    /**
     * Checks if the card is The Ripper.
     *
     * @return true if the card is The Ripper, false otherwise
     */
    public boolean isTheRipper() {
        return name.equals("The Ripper");
    }

    /**
     * Checks if the card is Miraj.
     *
     * @return true if the card is Miraj, false otherwise
     */
    public boolean isMiraj() {
        return name.equals("Miraj");
    }

    /**
     * Decreases the attack damage of the card by a given value.
     *
     * @param n the amount to decrease attack damage by
     */
    public final void decreaseAttack(final int n) {
        this.attackDamage -= n;
    }

    /**
     * Increases the health of the card by a given value.
     *
     * @param n the amount to increase health by
     */
    public final void increaseHealth(final int n) {
        this.health += n;
    }

    /**
     * Increases the attack damage of the card by a given value.
     *
     * @param n the amount to increase attack damage by
     */
    public final void increaseAttackDamage(final int n) {
        this.attackDamage += n;
    }

    /**
     * Checks if an attack from one row to another is valid.
     *
     * @param rowAttack   the row of the attacking card
     * @param rowAttacked the row of the attacked card
     * @return true if the attack is on an enemy card, false otherwise
     */
    public final boolean attackedIsEnemyCard(final int rowAttack, final int rowAttacked) {
        return (rowAttack != FRONT_ROW_PLAYER_2 || rowAttacked == BACK_ROW_PLAYER_2)
                && (rowAttack != BACK_ROW_PLAYER_2 || rowAttacked == FRONT_ROW_PLAYER_2)
                && (rowAttack != FRONT_ROW_PLAYER_1 || rowAttacked == BACK_ROW_PLAYER_1)
                && (rowAttack != BACK_ROW_PLAYER_1 || rowAttacked == FRONT_ROW_PLAYER_1)
                && rowAttack != rowAttacked;
    }

}
