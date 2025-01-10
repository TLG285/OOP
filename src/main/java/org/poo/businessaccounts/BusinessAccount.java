package org.poo.businessaccounts;

import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.commands.CreateCommands;
import org.poo.entities.User;
import org.poo.find.FindCommands;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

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

    public BusinessAccount(final String currency, final int timestamp, final Double interestRate) {
        super(currency, timestamp, interestRate);
        this.managers = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.spendingLimit = getSpendingLimit(currency);
        this.depositLimit = getDepositLimit(currency);
        this.accountSpendings = new HashMap<>();
        this.accountDeposits = new HashMap<>();
    }

    private double getSpendingLimit(String currency) {
        return 500.0 * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);

    }

    private double getDepositLimit(String currency) {
        return 500.0 * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);
    }

    @Override
    public void addUser(User user, String role) {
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


    @Override
    public void accept(BusinessVisitor.BusinessAccountVisitor visitor) {

    }

    public double getAccountSpending(String email) {
        if (!accountSpendings.containsKey(email)) {
            return 0.0;
        } else {
            return accountSpendings.get(email);
        }
    }

    public double getAccountDeposit(String email) {
        if (!accountDeposits.containsKey(email)) {
            return 0.0;
        } else {
            return accountDeposits.get(email);
        }
    }

    @Override
    public String getType() {
        return "business";
    }
}
