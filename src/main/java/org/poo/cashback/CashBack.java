package org.poo.cashback;

import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

/**
 * CashBack class implements different cashback strategies for users and accounts.
 * It uses the Strategy pattern to define various cashback strategies like number
 * of transactions
 * and spending threshold, and the Factory pattern for creating cashback plans based
 * on the user's service plan.
 */
public class CashBack {

    // Constants for magic numbers
    private static final double FOOD_CASHBACK = 2.0 / 100;
    private static final double CLOTHES_CASHBACK = 5.0 / 100;
    private static final double TECH_CASHBACK = 10.0 / 100;
    private static final int FOOD_TRANSACTIONS = 2;
    private static final int CLOTHES_TRANSACTIONS = 5;
    private static final int TECH_TRANSACTIONS = 10;

    public interface CashBackStrategy {
        /**
         * Calculates cashback based on the given user, account, and commerciant.
         *
         * @param user        The user for whom the cashback is being calculated.
         * @param account     The account associated with the user.
         * @param commerciant The commerciant involved in the transaction.
         * @return The cashback amount.
         */
        double getCashBack(User user, Account account, Commerciant commerciant);
    }

    /**
     * Cashback strategy based on the number of transactions a user makes
     * with a specific commerciant.
     */
    public static final class NrOfTransactions implements CashBackStrategy {
        @Override
        public double getCashBack(final User user, final Account account,
                                  final Commerciant commerciant) {
            String type = commerciant.getType();

            switch (type) {
                case "Food":
                    if (account.getNoOfTransactions("Food").equals(
                            FOOD_TRANSACTIONS)) {
                        return FOOD_CASHBACK;
                    }
                    break;
                case "Clothes":
                    if (account.getNoOfTransactions("Clothes").equals(
                            CLOTHES_TRANSACTIONS)) {
                        return CLOTHES_CASHBACK;
                    }
                    break;
                case "Tech":
                    if (account.getNoOfTransactions("Tech").equals(
                            TECH_TRANSACTIONS)) {
                        return TECH_CASHBACK;
                    }
                    break;
                default:
                    return 0.0;
            }
            return 0.0;
        }
    }

    /**
     * Cashback strategy based on spending thresholds for a user and account.
     */
    public static final class SpendingThreshold implements CashBackStrategy {
        @Override
        public double getCashBack(final User user, final Account account,
                                  final Commerciant commerciant) {
            Double amount = account.getSpendingThreshold(commerciant);
            Double amountInRon = amount * BankingInfo.getExchangeRates().findExchangeRate(
                    account.getCurrency(), "RON");
            switch (user.getCurrentPlanType()) {
                case standard:
                case student:
                    return executeStandardCashBack(amountInRon);
                case silver:
                    return executeSilverCashBack(amountInRon);
                case gold:
                    return executeGoldCashBack(amountInRon);
                default:
                    return 0.0;
            }
        }

        private double executeGoldCashBack(final double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.gold;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);
        }

        private double executeSilverCashBack(final double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.silver;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);
        }

        private double executeStandardCashBack(final double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.standard;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);
        }
    }
}
