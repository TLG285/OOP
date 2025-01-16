package org.poo.serviceplan;

/**
 * Represents a service plan with commission and cashback calculation methods.
 * This class is intended to be extended for different types of plans.
 */
public class Plan {

    private double commision = 0.0;

    // Constant values to avoid magic numbers
    private static final double CASHBACK_0_5 = 0.5 / 100;
    private static final double CASHBACK_0_55 = 0.55 / 100;
    private static final double CASHBACK_0_7 = 0.7 / 100;

    private static final int MIN_THRESHOLD = 100;
    private static final int MED_THRESHOLD = 300;
    private static final int MAX_THRESHOLD = 500;

    /**
     * Gets the commission for the given amount.
     *
     * @param amount The amount for which the commission is calculated.
     * @return The calculated commission.
     */
    public double getCommision(final double amount) {
        return 0.0; // Default implementation returns 0 commission.
    }

    /**
     * Calculates the cashback for a given amount based on predefined thresholds.
     *
     * @param amount The amount for which the cashback is calculated.
     * @return The cashback percentage for the given amount.
     */
    public double getCashBack(final double amount) {
        if (amount <= MED_THRESHOLD && amount > MIN_THRESHOLD) {
            return CASHBACK_0_5; // Cashback is 0.5% for amounts between 100 and 300
        } else if (amount >= MED_THRESHOLD && amount < MAX_THRESHOLD) {
            return CASHBACK_0_55; // Cashback is 0.55% for amounts between 300 and 500
        } else if (amount >= MAX_THRESHOLD) {
            return CASHBACK_0_7; // Cashback is 0.7% for amounts above 500
        } else {
            return 0.0; // No cashback for amounts below 100
        }
    }

    /**
     * Gets the commission for the given amount.
     * Default implementation returns 0.0. Subclasses can override this method for specific logic.
     *
     * @return The calculated commission.
     */
    public double getCommision() {
        return commision;
    }

    /**
     * Sets the commission for the plan.
     *
     * @param commision The commission to set, represented as a percentage (e.g., 0.05 for 5%).
     */
    public void setCommision(final double commision) {
        this.commision = commision;
    }
}
