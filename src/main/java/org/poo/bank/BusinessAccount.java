package org.poo.bank;

import java.util.ArrayList;

public class BusinessAccount extends Account {
    private ArrayList<BusinessVisitor.BusinessUser> users;
    private double spendingLimit;
    private double depositLimit;

    public BusinessAccount(final String currency, final int timestamp, final Double interestRate) {
        super(currency, timestamp, interestRate);
        this.users = new ArrayList<>();
        this.spendingLimit = 500.0; // Limitele inițiale
        this.depositLimit = 500.0;
    }

    public void addUser(BusinessVisitor.BusinessUser user) {
        this.users.add(user);
    }

    public void accept(BusinessVisitor.BusinessAccountVisitor visitor) {
        visitor.visit(this);
        for (BusinessVisitor.BusinessUser user : users) {
            user.accept(visitor);
        }
    }
    @Override
    public String getType() {
        return "business";
    }
}
