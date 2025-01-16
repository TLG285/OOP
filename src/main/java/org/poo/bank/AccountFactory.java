package org.poo.bank;

import org.poo.businessaccounts.BusinessAccount;

/**
 * A factory class to create different types of accounts.
 * This class provides a static method to create savings, business, or classic accounts.
 */
public final class AccountFactory {
    private AccountFactory() {
        throw new UnsupportedOperationException("utility class");
    }

    /**
     * Creates an account of the specified type.
     *
     * @param accountType  The type of the account (e.g., "savings", "business",
     *                     "classic").
     * @param currency     The currency for the account.
     * @param timestamp    The timestamp when the account is created.
     * @param interestRate The interest rate for the account.
     * @return The created account.
     * @throws IllegalArgumentException If the account type is invalid.
     */
    public static Account createAccount(final String accountType, final String currency,
                                        final int timestamp, final double interestRate) {
        switch (accountType.toLowerCase()) {
            case "savings":
                return new SavingsAccount(currency, timestamp, interestRate);
            case "business":
                return new BusinessAccount(currency, timestamp, interestRate);
            case "classic":
                return new Account(currency, timestamp, interestRate);
            default:
                throw new IllegalArgumentException("Invalid account type: " + accountType);
        }
    }
}
