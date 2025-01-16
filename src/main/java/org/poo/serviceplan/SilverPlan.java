package org.poo.serviceplan;

/**
 * Represents the Silver Plan.
 * This class calculates commission and cashback for transactions under the Silver Plan.
 */
public class SilverPlan extends Plan {
    private static final double DEFAULT_COMMISSION_RATE = 0.001; // 0.1%
    private static final double LOW_CASHBACK_RATE = 0.003; // 0.3%
    private static final double MEDIUM_CASHBACK_RATE = 0.004; // 0.4%
    private static final double HIGH_CASHBACK_RATE = 0.005; // 0.5%
    private static final int MIN_THRESHOLD = 100;
    private static final int MED_THRESHOLD = 300;
    private static final int MAX_THRESHOLD = 500;

    /**
     * Returns the commission rate for a given transaction amount.
     *
     * @param amount the transaction amount.
     * @return the commission rate as a fraction of 1.
     */
    @Override
    public double getCommision(final double amount) {
        if (amount < MAX_THRESHOLD) {
            return 0.0;
        }
        return DEFAULT_COMMISSION_RATE;
    }

    /**
     * Calculates cashback based on the transaction amount.
     *
     * @param amount the transaction amount.
     * @return the cashback percentage as a fraction of 1.
     */
    public double getCashBack(final double amount) {

        if (amount < MED_THRESHOLD && amount > MIN_THRESHOLD) {
            return LOW_CASHBACK_RATE;
        } else if (amount >= MED_THRESHOLD && amount < MAX_THRESHOLD) {
            return MEDIUM_CASHBACK_RATE;
        } else if (amount >= MAX_THRESHOLD) {
            return HIGH_CASHBACK_RATE;
        } else {
            return 0.0;

        }


    }
}
