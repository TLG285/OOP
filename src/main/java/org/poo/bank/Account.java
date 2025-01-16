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
import java.util.Optional;

@Getter
@Setter
public class Account {
    private final int ballanceDif = 30;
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

    public Account() {
    }

    /**
     * Constructor to create a new Account with specified currency, type, and timestamp.
     * The IBAN is auto-generated, and default values are assigned to other fields.
     *
     * @param currency  The currency of the account.
     * @param timestamp The creation timestamp of the account.
     */
    public Account(final String currency, final int timestamp, final Double interestRate) {
        this.iban = Utils.generateIBAN();
        this.currency = currency;
        this.cards = new ArrayList<>();
        this.timestamp = timestamp;
        this.alias = "nu_e_setat";
        this.minBalance = 0.0;
        ObjectMapper mapper = new ObjectMapper();
        this.interestRate = interestRate;
        this.accountTransaction = new ObjectMapper().createArrayNode();
        this.discounts = new HashMap<>();
        this.commerciants = new ObjectMapper().createArrayNode();
        totalSpentSum = 0.0;
    }

    /**
     * function which returns the number of transactions
     *
     * @return
     */
    public Integer getNoOfTransactions(String type) {
        return CreateCommands.createTransactionsNumber(accountTransaction, type);
    }

    /**
     * function which returns the spent amount sum
     *
     * @return
     */
    public double getSpendingThreshold(Commerciant commerciant) {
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
        return this.balance - this.minBalance <= ballanceDif;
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

    public HashMap<String, Double> getAccountSpendings() {
        return null;
    }

    public HashMap<String, Double> getAccountDeposits() {
        return null;
    }

    public double getAccountSpending(String email) {
        return 0.0;
    }

    public double getAccountDeposit(String account) {
        return 0.0;
    }

    public void setOwner(User owner) {
        return;
    }

    public double getSpendingLimit() {
        return 0;
    }

    public double getDepositLimit() {
        return 0;
    }

    public void setSpendingLimit(double spendingLimit) {
        return;
    }

    public void setDepositLimit(double spendingLimit) {
        return;
    }

    public ArrayList<User> getEmployees() {
        return null;
    }

    public ArrayList<User> getManagers() {
        return null;
    }

    public User getOwner() {
        return null;
    }

    public void addUser(User user, String role) {
        return;
    }

    public void accept(BusinessVisitor.BusinessAccountVisitor visitor) {
        return;
    }

    public String getType() {
        return "classic";
    }
}
