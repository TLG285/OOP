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

    public static Account findAccountByIbanAndAccounts(final String iban,
                                                       final ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getIban().equals(iban)) {
                return account;
            }
        }
        return null;
    }

    /**
     * Finds the first {@link Account} that matches the specified currency from a list of accounts.
     *
     * @param currency the currency to search for
     * @param accounts the list of {@link Account} objects to search through
     */
    public static Account findFirstClasicAccountByCurrency(final String currency,
                                                           final ArrayList<Account> accounts) {
        for (Account account : accounts) {
            if (account.getCurrency().equals(currency) && account.getType().equals("classic")) {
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

    public static User findUserByIbanAndUsers(final String iban,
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

    /**
     * Finds an {@link Account} by a card number associated with it from a list of accounts.
     *
     * @param cardNumber the card number to search for
     * @param accounts   the list of {@link Account} objects to search through
     * @return the {@link Account} if found, otherwise {@code null}
     */
    public static Account findAccountByCardNumber(final String cardNumber,
                                                  final ArrayList<Account> accounts) {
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
