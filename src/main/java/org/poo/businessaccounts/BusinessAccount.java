package org.poo.businessaccounts;

import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.User;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a business account in the banking system.
 * This class extends the {@link Account} class and adds additional
 * functionalities specific to business accounts, such as managing users,
 * spending limits, and deposits.
 */
@Getter
@Setter
public class BusinessAccount extends Account {

    private User owner;
    private ArrayList<User> managers;
    private ArrayList<User> employees;
    private double spendingLimit;
    private double depositLimit;
    private HashMap<String, Double> accountSpendings;
    private HashMap<String, Double> accountDeposits;

    private static final double DEFAULT_LIMIT = 500.0;

    public BusinessAccount(final String currency, final int timestamp, final Double interestRate) {
        super(currency, timestamp, interestRate);
        this.managers = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.spendingLimit = getSpendingLimit(currency);
        this.depositLimit = getDepositLimit(currency);
        this.accountSpendings = new HashMap<>();
        this.accountDeposits = new HashMap<>();
    }

    private double getSpendingLimit(final String currency) {
        return DEFAULT_LIMIT * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);
    }

    private double getDepositLimit(final String currency) {
        return DEFAULT_LIMIT * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);
    }

    /**
     * Adds a user to the account with a specific role.
     * @param user The user to be added.
     * @param role The role of the user (e.g., "manager" or "employee").
     * @throws IllegalArgumentException If the role is invalid.
     */
    @Override
    public void addUser(final User user, final String role) {
        switch (role) {
            case "manager":
                this.managers.add(user);
                break;
            case "employee":
                this.employees.add(user);
                break;
            default:
                throw new IllegalArgumentException("Invalid role");
        }
    }

    /**
     * Accepts a business account visitor.
     * @param visitor The visitor to accept.
     */
    @Override
    public void accept(final BusinessVisitor.BusinessAccountVisitor visitor) {
        // Implementation for visitor pattern
    }

    /**
     * Gets the total spending for the given user.
     * @param email The email of the user.
     * @return The total spending by the user.
     */
    public double getAccountSpending(final String email) {
        return accountSpendings.getOrDefault(email, 0.0);
    }

    /**
     * Gets the total deposit for the given user.
     * @param email The email of the user.
     * @return The total deposit by the user.
     */
    public double getAccountDeposit(final String email) {
        return accountDeposits.getOrDefault(email, 0.0);
    }

    /**
     * Returns the type of account, which is "business" in this case.
     * @return The account type as a string.
     */
    @Override
    public String getType() {
        return "business";
    }
}
