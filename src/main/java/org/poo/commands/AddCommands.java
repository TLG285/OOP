package org.poo.commands;

import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.businessaccounts.BusinessAccount;
import org.poo.entities.Commerciant;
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

        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        Commerciant commerciant = BankingInfo.getCommerciants().get(command.getCommerciant());
        for (int j = 0; j < users.size(); j++) {
            Account account =
                    FindCommands.findAccountByIbanAndAccounts(command.getAccount(),
                            users.get(j).getAccounts());
            if (account != null) {
                if (account.getClass().equals(BusinessAccount.class)) {
                    if (!account.getManagers().contains(user)
                            && !account.getEmployees().contains(user)
                            && !account.getOwner().equals(user)) {
                        return;
                    }
                    if (account.getEmployees().contains(user)) {
                        if (command.getAmount() >= account.getDepositLimit()) {
                            return;
                        }
                    }

                    account.addFunds(command.getAmount());
                    if (account.getAccountDeposits().containsKey(command.getEmail())) {
                        account.getAccountDeposits().put(command.getEmail(), command.getAmount()
                                + account.getAccountDeposits().get(command.getEmail()));
                    } else {
                        account.getAccountDeposits().put(command.getEmail(), command.getAmount());
                    }
                    return;

                }
                account.addFunds(command.getAmount());
                return;
            }
        }
    }

}
