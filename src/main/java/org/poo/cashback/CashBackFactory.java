package org.poo.cashback;

import org.poo.bank.Account;
import org.poo.entities.Commerciant;
import org.poo.entities.User;

//am folosit factory
public class CashBackFactory {
    public static double createCashBack(String cashBack, User user, Account account, Commerciant commerciant) {
        switch (cashBack) {
            case "nrOfTransactions":
                return new CashBack.nrOfTransactions().getCashBack(user, account, commerciant);
            case "spendingThreshold":
                return new CashBack.spendingThreshold().getCashBack(user, account, commerciant);
            default:
                return 0;
        }
    }
}
