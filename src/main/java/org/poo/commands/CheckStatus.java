package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

public final class CheckStatus {
    private CheckStatus() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Checks the status of a card based on its card number and
     * provides a description of the status.
     *
     * @param users The list of all users in the system.
     * @param input The command input containing the card number and timestamp.
     * @return An ObjectNode containing the card's status description
     * or {@code null} if the card is not found.
     */
    public static ObjectNode checkCardStatus(final ArrayList<User> users,
                                             final CommandInput input) {
        ObjectNode status = new ObjectMapper().createObjectNode();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                for (Card card : account.getCards()) {
                    if (card.getCardNumber().equals(input.getCardNumber())) {
                        if (card.isFrozen()) {
                            status.put("timestamp", input.getTimestamp());
                            status.put("description",
                                    "The card is frozen");
                            return status;
                        }
                        if (account.checkWarning()) {
                            status.put("timestamp", input.getTimestamp());
                            status.put("description",
                                    "You have reached the minimum amount of "
                                            + "funds, the card will be frozen");
                            user.getTransactions().add(status);
                            return status;
                        }
                        if (card.getStatus().equals("active")) {
                            status.put("timestamp", input.getTimestamp());
                            status.put("description", "The card is online");
                            return status;
                        }
                    }
                }
            }
        }
        return null;
    }
    /**
     * Checks if there is a "classic" type account in the provided list of accounts.
     *
     * @param accounts The list of accounts to search for an account with type "classic".
     * @return The first "classic" account found, or null if no such account exists.
     */
    public static Account checkClasicAccountExistance(final ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getType().equals("classic")) {
                return account;
            }
        }
        return null;
    }
}
