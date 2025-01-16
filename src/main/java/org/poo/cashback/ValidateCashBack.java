package org.poo.cashback;

import java.util.ArrayList;

public final class ValidateCashBack {
    private ValidateCashBack() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    /**
     * Determines whether cashback should be applied based on previous discounts.
     *
     * @param discounts The list of previous discounts applied.
     * @param currentDiscount The current discount to check.
     * @return {@code true} if cashback can be applied (i.e., the current discount is unique);
     *         {@code false} if the current discount has already been applied.
     */
    public static boolean applyCashBack(final ArrayList<Double> discounts,
                                        final Double currentDiscount) {
        if (discounts == null || discounts.isEmpty()) {
            return true;
        }
        for (final Double discount : discounts) {
            if (discount.equals(currentDiscount)) {
                return false;
            }
        }
        return true;
    }
}
