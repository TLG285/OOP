package org.poo.serviceplan;

/**
 * Represents the standard plan.
 * This class calculates commission and cashback for transactions under the standard plan.
 */
public class StandardPlan extends Plan {

    private static final double DEFAULT_COMMISSION_RATE = 0.002; // 0.2%
    private static final double LOW_CASHBACK_RATE = 0.001; // 0.1%
    private static final double MEDIUM_CASHBACK_RATE = 0.002; // 0.2%
    private static final double HIGH_CASHBACK_RATE = 0.0025; // 0.25%
    private static final int MIN_THRESHOLD = 100;
    private static final int MED_THRESHOLD = 300;
    private static final int MAX_THRESHOLD = 500;

    private final double commission = DEFAULT_COMMISSION_RATE;

    /**
     * Returns the commission rate for a given amount.
     *
     * @param amount the transaction amount (should be final to prevent accidental modification).
     * @return the commission rate.
     */
    @Override
    public double getCommision(final double amount) {
        return commission;
    }

    /**
     * Calculates cashback based on the transaction amount.
     *
     * @param amount the transaction amount (should be final to prevent accidental modification).
     * @return the cashback percentage as a fraction of 1.
     */
    public double getCashBack(final double amount) {
        if (amount > MIN_THRESHOLD && amount <= MED_THRESHOLD) {
            return LOW_CASHBACK_RATE;
        } else if (amount > MED_THRESHOLD && amount < MAX_THRESHOLD) {
            return MEDIUM_CASHBACK_RATE;
        } else if (amount >= MAX_THRESHOLD) {
            return HIGH_CASHBACK_RATE;
        } else {
            return 0.0;
        }
    }
}
