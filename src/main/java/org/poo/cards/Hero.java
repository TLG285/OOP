package org.poo.cards;

import java.util.ArrayList;

/**
 * The Hero class extends Card and represents a hero with specific properties.
 */
public final class Hero extends Card {

    /**
     * Constructor for creating a Hero instance.
     *
     * @param mana         the mana cost of the hero
     * @param health       the health of the hero
     * @param attackDamage the attack damage of the hero
     * @param description  the hero's description
     * @param colors       the colors associated with the hero
     * @param name         the name of the hero
     */
    public Hero(final int mana, final int health, final int attackDamage,
                final String description, final ArrayList<String> colors,
                final String name) {
        super(mana, health, attackDamage, description, colors, name);
    }

    /**
     * Sets the hero's health to its default value.
     */
    public void setHealth() {
        final int defaultHealth = 30;
        super.setHealth(defaultHealth);
    }
}
