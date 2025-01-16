package org.poo.payments;

import org.poo.fileio.CommandInput;

public final class PaymentFactory {
    private PaymentFactory() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Factory method to create a payment instance based on the specified payment type.
     *
     * @param paymentType the type of the payment (e.g., "equal", "custom")
     * @param input       the {@link CommandInput} containing details about the payment
     * @param strategy    the strategy associated with the payment (e.g., calculation method)
     */
    public static Payment createPayment(final String paymentType,
                                        final CommandInput input, final String strategy) {
        switch (paymentType) {
            case "equal":
                return new EqualPayment(input, strategy);
            case "custom":
                return new CustomPayment(input, strategy);
            default:
                return null;
        }
    }
}
