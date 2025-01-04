package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

public class Transfer {
    public static String transferBetweenAccounts(User user, Account from, Account to, Double amount, ExchangeRate exchangeRate) {
        Double fromBallance = from.getBalance();
        if (fromBallance < amount) {
            return "Insufficient funds";
        }
        if (fromBallance >= amount) {
            Double rate = exchangeRate.findExchangeRate(from.getCurrency(), to.getCurrency());
            Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
            assert currentPlan != null;
            double amountInRon = amount * exchangeRate.findExchangeRate(from.getCurrency(), "RON");
            double commisionRate = currentPlan.getCommision(amountInRon);
            double commision = amount * commisionRate;
            from.removeFunds(amount + commision);
            to.addFunds(amount * rate);
            return "Sufficient funds";
        }
        return "Insufficient funds";
    }
}
