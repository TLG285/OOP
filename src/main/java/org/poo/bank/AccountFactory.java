package org.poo.bank;

import org.poo.businessaccounts.BusinessAccount;

public class AccountFactory {
    public static Account createAccount(String accountType, String currency, int timestamp, double interestRate) {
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
