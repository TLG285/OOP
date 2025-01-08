package org.poo.businessaccounts;

import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.entities.User;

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
        this.spendingLimit = 500.0;
        this.depositLimit = 500.0;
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
