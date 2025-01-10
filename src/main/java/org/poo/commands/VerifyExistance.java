package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;

public class VerifyExistance {

    public static boolean EmailExistInBankingAccount(String email, Account account) {
        if (account.getOwner().getEmail().equals(email)) {
            System.out.println("Email " + email + " exist in Banking Account");
            return true;
        }

        for (User user : account.getEmployees()) {
            if (user.getEmail().equals(email)) {
                System.out.println("Email " + email + " exist in Banking Account");
                return true;
            }
        }

        for (User user : account.getManagers()) {
            if (user.getEmail().equals(email)) {
                System.out.println("Email " + email + " exist in Banking Account");
                return true;
            }
        }
        return false;
    }
}
