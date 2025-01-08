package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public final class AddCommands {
    private AddCommands() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Adds funds to the specified account based on the provided command input.
     *
     * @param command The command input containing the account IBAN and the amount to be added.
     * @param users   The list of all users in the system.
     */

    public static void funds(final CommandInput command,
                             final ArrayList<User> users) {
        for (int j = 0; j < users.size(); j++) {
            Account account =
                    FindCommands.findAccountByIBANAndAccounts(command.getAccount(),
                            users.get(j).getAccounts());
            if (account != null) {
                account.addFunds(command.getAmount());
                return;
            }
        }
    }

}
