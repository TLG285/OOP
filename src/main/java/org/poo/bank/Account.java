package org.poo.bank;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.Getter;
import lombok.Setter;
import org.poo.businessaccounts.BusinessVisitor;
import org.poo.commands.CreateCommands;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.utils.Utils;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Represents a bank account with various functionalities like transactions,
 * card management, and more.
 * This class is designed for extension (can be subclassed).
 */
@Getter
@Setter
public class Account {
    private static final int BALANCE_DIFF = 30;
    private String alias;
    private String iban;
    private double balance;
    private String currency;
    private Double interestRate;
    private ArrayList<Card> cards;
    private int timestamp;
    private double minBalance;
    private ArrayNode accountTransaction;
    private HashMap<String, ArrayList<Double>> discounts;
    private Double totalSpentSum;
    private ArrayNode commerciants;

    /**
     * Default constructor for creating an account with no parameters.
     */
    public Account() {
        // Default constructor
    }

    /**
     * Constructor to create a new Account with specified currency, type, and timestamp.
     * The IBAN is auto-generated, and default values are assigned to other fields.
     *
     * @param currency     The currency of the account.
     * @param timestamp    The creation timestamp of the account.
     * @param interestRate The interest rate for the account.
     */
    public Account(final String currency, final int timestamp, final Double interestRate) {
        this.iban = Utils.generateIBAN();
        this.currency = currency;
        this.cards = new ArrayList<>();
        this.timestamp = timestamp;
        this.alias = "nu_e_setat";
        this.minBalance = 0.0;
        this.interestRate = interestRate;
        this.accountTransaction = new ObjectMapper().createArrayNode();
        this.discounts = new HashMap<>();
        this.commerciants = new ObjectMapper().createArrayNode();
        this.totalSpentSum = 0.0;
    }

    /**
     * Returns the number of transactions of a specific type for this account.
     *
     * @param type The type of transaction (e.g., "credit", "debit").
     * @return The number of transactions of the specified type.
     */
    public Integer getNoOfTransactions(final String type) {
        return CreateCommands.createTransactionsNumber(accountTransaction, type);
    }

    /**
     * Returns the total sum of amounts spent on this account for a given commerciant.
     *
     * @param commerciant The commerciant to filter transactions.
     * @return The total spending amount for the specified commerciant.
     */
    public double getSpendingThreshold(final Commerciant commerciant) {
        return CreateCommands.createTransactionsAmountSum(accountTransaction, commerciant);
    }

    /**
     * Adds a card to the list of cards associated with the account.
     *
     * @param card The card to be added.
     */
    public void addCard(final Card card) {
        this.cards.add(card);
    }

    /**
     * Adds a one-time card to the list of cards associated with the account.
     *
     * @param card The one-time card to be added.
     */
    public void addOneTimeCard(final OneTimeCard card) {
        this.cards.add(card);
    }

    /**
     * Checks if the account balance is close to the minimum balance threshold.
     * A warning is triggered if the difference is less than or equal to 30.
     *
     * @return True if a warning condition exists, false otherwise.
     */
    public boolean checkWarning() {
        return this.balance - this.minBalance <= BALANCE_DIFF;
    }

    /**
     * Adds funds to the account balance.
     *
     * @param funds The amount of funds to be added.
     */
    public void addFunds(final double funds) {
        this.balance += funds;
    }

    /**
     * Removes funds from the account balance.
     *
     * @param funds The amount of funds to be removed.
     */
    public void removeFunds(final double funds) {
        this.balance -= funds;
    }

    /**
     * Retrieves account spendings in a HashMap format.
     * Returns null for the current method implementation.
     *
     * @return A map of account spendings.
     */
    public HashMap<String, Double> getAccountSpendings() {
        // Placeholder: return actual spendings if implemented
        return null;
    }

    /**
     * Retrieves account deposits in a HashMap format.
     * Returns null for the current method implementation.
     *
     * @return A map of account deposits.
     */
    public HashMap<String, Double> getAccountDeposits() {
        // Placeholder: return actual deposits if implemented
        return null;
    }

    /**
     * Retrieves the account spending for a specific email.
     *
     * @param email The email for which to retrieve the spending.
     * @return The spending for the specified email.
     */
    public double getAccountSpending(final String email) {
        // Placeholder: return actual account spending for email if implemented
        return 0.0;
    }

    /**
     * Retrieves the account deposit for a specific account.
     *
     * @param account The account for which to retrieve the deposit.
     * @return The deposit for the specified account.
     */
    public double getAccountDeposit(final String account) {
        // Placeholder: return actual account deposit if implemented
        return 0.0;
    }

    /**
     * Sets the owner of the account.
     *
     * @param owner The owner to be set.
     */
    public void setOwner(final User owner) {
        // Placeholder: set owner if implemented
        return;
    }

    /**
     * Retrieves the spending limit for the account.
     *
     * @return The spending limit for the account.
     */
    public double getSpendingLimit() {
        // Placeholder: return actual spending limit if implemented
        return 0;
    }

    /**
     * Retrieves the deposit limit for the account.
     *
     * @return The deposit limit for the account.
     */
    public double getDepositLimit() {
        // Placeholder: return actual deposit limit if implemented
        return 0;
    }

    /**
     * Sets the spending limit for the account.
     *
     * @param spendingLimit The spending limit to be set.
     */
    public void setSpendingLimit(final double spendingLimit) {
        // Placeholder: set spending limit if implemented
        return;
    }

    /**
     * Sets the deposit limit for the account.
     *
     * @param spendingLimit The deposit limit to be set.
     */
    public void setDepositLimit(final double spendingLimit) {
        // Placeholder: set deposit limit if implemented
        return;
    }

    /**
     * Retrieves the list of employees associated with the account.
     *
     * @return The list of employees.
     */
    public ArrayList<User> getEmployees() {
        // Placeholder: return list of employees if implemented
        return null;
    }

    /**
     * Retrieves the list of managers associated with the account.
     *
     * @return The list of managers.
     */
    public ArrayList<User> getManagers() {
        // Placeholder: return list of managers if implemented
        return null;
    }

    /**
     * Retrieves the owner of the account.
     *
     * @return The owner of the account.
     */
    public User getOwner() {
        // Placeholder: return owner if implemented
        return null;
    }

    /**
     * Adds a user with a specified role to the account.
     *
     * @param user The user to be added.
     * @param role The role of the user (e.g., "manager", "employee").
     */
    public void addUser(final User user, final String role) {
        // Placeholder: add user with role if implemented
        return;
    }

    /**
     * Accepts a business account visitor to perform operations on this account.
     *
     * @param visitor The visitor to accept.
     */
    public void accept(final BusinessVisitor.BusinessAccountVisitor visitor) {
        // Placeholder: accept visitor if implemented
        return;
    }

    /**
     * Returns the type of the account.
     *
     * @return The type of the account (e.g., "classic").
     */
    public String getType() {
        return "classic";
    }
}
