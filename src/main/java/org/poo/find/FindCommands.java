package org.poo.find;

import org.poo.bank.Account;
import org.poo.entities.User;

import java.util.ArrayList;

public class FindCommands {
    public static User findUserByEmail(String email, ArrayList<User> users) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }

    public static Account findAccountByIBANAndUser(String IBAN, ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getIBAN().equals(IBAN)) {
                return account;
            }
        }
        return null;
    }

    public static User findUserByIBANAndUsers(String IBAN, ArrayList<User> users) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIBAN().equals(IBAN)) {
                    return user;
                }
            }
        }
        return null;
    }

    public static Account findAccountByAccountNumber(String accountNumber, ArrayList<User> users) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIBAN().equals(accountNumber)) {
                    return account;
                }
            }
        }
        return null;
    }
}
