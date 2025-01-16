package org.poo.serviceplan;

/**
 * Represents the Gold service plan which offers cashback and commission policies.
 */
public class GoldPlan extends Plan {
    private static final double CASHBACK_0_5 = 0.5 / 100;
    private static final double CASHBACK_0_55 = 0.55 / 100;
    private static final double CASHBACK_0_7 = 0.7 / 100;
    private static final int MIN_THRESHOLD = 100;
    private static final int MED_THRESHOLD = 300;
    private static final int MAX_THRESHOLD = 500;

    /**
     * Gets the commission for the given amount.
     * In the case of the GoldPlan, the commission is always 0.0.
     *
     * @param amount The amount for which the commission is calculated.
     * @return The commission, which is 0.0 for the GoldPlan.
     */
    @Override
    public double getCommision(final double amount) {
        return 0.0;
    }

    /**
     * Calculates the cashback for a given amount based on predefined thresholds.
     *
     * @param amount The amount for which the cashback is calculated.
     * @return The cashback percentage for the given amount.
     */
    @Override
    public double getCashBack(final double amount) {
        if (amount <= MED_THRESHOLD && amount > MIN_THRESHOLD) {
            return CASHBACK_0_5;
        } else if (amount >= MED_THRESHOLD && amount < MAX_THRESHOLD) {
            return CASHBACK_0_55;
        } else if (amount >= MAX_THRESHOLD) {
            return CASHBACK_0_7;
        } else {
            return 0.0;
        }
    }
}
