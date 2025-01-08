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

@Getter
@Setter
public class BusinessAccount extends Account {


    private ArrayList<User> owners;
    private ArrayList<User> managers;
    private ArrayList<User> employees;
    private double spendingLimit;
    private double depositLimit;

    public BusinessAccount(final String currency, final int timestamp, final Double interestRate) {
        super(currency, timestamp, interestRate);
        this.owners = new ArrayList<>();
        this.managers = new ArrayList<>();
        this.employees = new ArrayList<>();
        this.spendingLimit = getSpendingLimit(currency);
        this.depositLimit = getDepositLimit(currency);
    }

    private double getSpendingLimit(String currency) {
        double initValue = 500.0 * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);
        return CreateCommands.roundToTwoDecimals(initValue);
    }

    private double getDepositLimit(String currency) {
        double initValue = 500.0 * BankingInfo.getExchangeRates().findExchangeRate("RON", currency);
        return CreateCommands.roundToTwoDecimals(initValue);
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
            case "owners":
                this.owners.add(user);
                break;
            default:
                throw new IllegalArgumentException("Invalid role");
        }
    }


    @Override
    public void accept(BusinessVisitor.BusinessAccountVisitor visitor) {

    }

    @Override
    public String getType() {
        return "business";
    }
}
