package org.poo.cashback;

import org.poo.entities.Commerciant;
import org.poo.entities.User;

//am folosit factory
public class CashBackFactory {
    public static double createCashBack(String cashBack, User user, Commerciant commerciant, Double amount) {
        switch (cashBack) {
            case "nrOfTransactions":
                return new CashBack.nrOfTransactions().getCashBack(user, commerciant, amount);
            case "spendingThreshold":
                return new CashBack.spendingThreshold().getCashBack(user, commerciant, amount);
            default:
                return 0;
        }
    }
}
