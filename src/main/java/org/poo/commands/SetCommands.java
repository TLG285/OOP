package org.poo.commands;

import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.fileio.CommandInput;

public class SetCommands {
    public static void setCardStatus(Card card, String status) {
        card.setStatus(status);

    }
}
