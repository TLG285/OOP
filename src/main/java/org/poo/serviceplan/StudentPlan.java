package org.poo.serviceplan;

/**
 * Represents a student-specific plan.
 * This class provides methods to calculate commission and cashback for student plans.
 */
public class StudentPlan extends Plan {

    /**
     * Calculates the commission for a given amount.
     *
     * @param amount the transaction amount (should be final to prevent accidental modification).
     * @return the commission for the amount.
     */
    @Override
    public double getCommision(final double amount) {
        return 0.0;
    }

    /**
     * Calculates cashback based on the given amount.
     *
     * @param amount the transaction amount (should be final to prevent accidental modification).
     * @return the cashback percentage as a fraction of 1.
     */
    public double getCashBack(final double amount) {
        final int minThreshold = 100;
        final int medThreshold = 300;
        final int maxThreshold = 500;
        final double lowCashbackRate = 0.001;  // 0.1%
        final double mediumCashbackRate = 0.002; // 0.2%
        final double highCashbackRate = 0.0025; // 0.25%

        if (amount > minThreshold && amount <= medThreshold) {
            return lowCashbackRate;
        } else if (amount > medThreshold && amount < maxThreshold) {
            return mediumCashbackRate;
        } else if (amount >= maxThreshold) {
            return highCashbackRate;
        } else {
            return 0.0;
        }
    }
}
