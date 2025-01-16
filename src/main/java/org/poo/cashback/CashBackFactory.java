package org.poo.cashback;

import org.poo.bank.Account;
import org.poo.entities.Commerciant;
import org.poo.entities.User;

/**
 * Factory class for creating different types of cashback calculations.
 */
public final class CashBackFactory {

    // Private constructor to prevent instantiation
    private CashBackFactory() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    /**
     * Creates a cashback value based on the specified cashback type.
     *
     * @param cashBack The type of cashback to be calculated.
     * @param user The user for whom the cashback is being calculated.
     * @param account The account of the user.
     * @param commerciant The commerciant associated with the transaction.
     * @return The cashback amount.
     */
    public static double createCashBack(final String cashBack,
                                        final User user,
                                        final Account account,
                                        final Commerciant commerciant) {
        switch (cashBack) {
            case "nrOfTransactions":
                return new CashBack.NrOfTransactions().getCashBack(user, account, commerciant);
            case "spendingThreshold":
                return new CashBack.SpendingThreshold().getCashBack(user, account, commerciant);
            default:
                return 0;
        }
    }
}
