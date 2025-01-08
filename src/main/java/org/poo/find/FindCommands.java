package org.poo.find;

import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.entities.User;

import java.util.ArrayList;

public final class FindCommands {
    private FindCommands() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Finds a user by their email.
     *
     * @param email the email of the user to find
     * @param users the list of users to search in
     * @return the user with the specified email, or null if not found
     */
    public static User findUserByEmail(final String email, final ArrayList<User> users) {
        for (User user : users) {
            if (user.getEmail().equals(email)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Finds an account by its iban.
     *
     * @param iban     the iban of the account to find
     * @param accounts the list of accounts of a certain user
     * @return the account with the specified iban, or null if not found
     */

    public static Account findAccountByIBANAndAccounts(final String iban,
                                                       final ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getIban().equals(iban)) {
                return account;
            }
        }
        return null;
    }

    public static Account findFirstAccountByCurrency(final String currency,
                                                     final ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getCurrency().equals(currency)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Finds a user by their account iban.
     *
     * @param iban  the iban of the account to search for
     * @param users the list of users to search through
     * @return the user associated with the specified iban, or null if not found
     */

    public static User findUserByIBANAndUsers(final String iban,
                                              final ArrayList<User> users) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(iban)) {
                    return user;
                }
            }
        }
        return null;
    }

    /**
     * Finds an account by its account number (IBAN).
     *
     * @param accountNumber the account number (IBAN) to search for
     * @param users         the list of users to search through
     * @return the account with the specified account number, or null if not found
     */

    public static Account findAccountByAccountNumber(final String accountNumber,
                                                     final ArrayList<User> users) {
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (account.getIban().equals(accountNumber)) {
                    return account;
                }
            }
        }
        return null;
    }

    public static Account findAccountByCardNumber(String cardNumber, ArrayList<Account> accounts) {
        for (Account account : accounts) {
            for (Card card : account.getCards()) {
                if (card.getCardNumber().equals(cardNumber)) {
                    return account;
                }
            }
        }
        return null;
    }
}
