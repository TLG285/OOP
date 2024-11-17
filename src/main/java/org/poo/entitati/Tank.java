package org.poo.entitati;

import org.poo.cards.Card;

import java.util.ArrayList;

public class Tank extends Card {
    /**
     * @param mana
     * @param health
     * @param attackDamage
     * @param description
     * @param colors
     * @param name
     */
    public Tank(final int mana, final int health, final int attackDamage, final String description,
                final ArrayList<String> colors, final String name) {
        super(mana, health, attackDamage, description, colors, name);
    }
}
