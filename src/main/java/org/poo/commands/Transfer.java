package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

/**
 * Utility class that handles transferring funds between accounts.
 */
public final class Transfer {

    private Transfer() {
        throw new UnsupportedOperationException("Utility class should not be instantiated.");
    }

    /**
     * Transfers funds between two accounts, taking into account the user's
     * service plan and exchange rates.
     *
     * @param user         The user making the transfer.
     * @param from         The account from which the funds will be transferred.
     * @param to           The account to which the funds will be transferred.
     * @param amount       The amount to be transferred.
     * @param exchangeRate The exchange rate service for currency conversion.
     * @return A string message indicating whether the transfer was successful or if there
     * were insufficient funds.
     */
    public static String transferBetweenAccounts(final User user, final Account from,
                                                 final Account to, final Double amount,
                                                 final ExchangeRate exchangeRate) {
        Double fromBalance = from.getBalance();
        if (fromBalance < amount) {
            return "Insufficient funds";
        }

        Double rateFromTo = exchangeRate.findExchangeRate(from.getCurrency(), to.getCurrency());
        Double rateFromToRon = exchangeRate.findExchangeRate(from.getCurrency(), "RON");

        Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
        assert currentPlan != null;

        double amountInRon = amount * rateFromToRon;
        double commissionRate = currentPlan.getCommision(amountInRon);
        double commission = amount * commissionRate;

        from.removeFunds(amount + commission);
        to.addFunds(amount * rateFromTo);

        return "Sufficient funds";
    }
}
