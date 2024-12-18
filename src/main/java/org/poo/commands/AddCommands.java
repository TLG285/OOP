package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class AddCommands {
    public static void Funds(CommandInput command, ArrayList<User> users) {
        for (int j = 0; j < users.size(); j++) {
            Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), users.get(j).getAccounts());
            if (account != null) {
                account.addFunds(command.getAmount());
            }
        }
    }

    public void Account(String currency, String accountType, int timestamp) {


    }
}
