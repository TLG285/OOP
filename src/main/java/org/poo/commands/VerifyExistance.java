package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;

public final class VerifyExistance {
    private VerifyExistance() {
        throw new AssertionError("Utility class");
    }

    /**
     * Checks if an email exists in the banking account
     * (either as the account owner, employee, or manager).
     *
     * @param email   the email to be checked
     * @param account the {@link Account} in which to search for the email
     * @return {@code true} if the email exists in the account, {@code false} otherwise
     */
    public static boolean emailExistInBankingAccount(final String email,
                                                     final Account account) {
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
