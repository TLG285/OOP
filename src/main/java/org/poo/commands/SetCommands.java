package org.poo.commands;

import org.poo.bank.Card;

public final class SetCommands {
    private SetCommands() {
        throw new IllegalStateException("Utility class");
    }
    /**
     * @param status sets status for a specified card
     */
    public static void setCardStatus(final Card card, final String status) {
        card.setStatus(status);
    }

}
