package org.poo.bank;

public class SavingsAccount extends Account {

    public SavingsAccount(final String currency, final int timestamp,
                          final double interestRate) {
        super(currency, timestamp, interestRate);
    }

    /**
     *
     * @return the account type
     */
    @Override
    public String getType() {
        return "savings";
    }
}
