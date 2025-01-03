package org.poo.bank;

public class BusinessAccount extends Account {
    public BusinessAccount() {
        super();
    }
    @Override
    public String getType() {
        return "business";
    }
}
