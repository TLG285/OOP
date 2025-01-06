package org.poo.payments;

import org.poo.fileio.CommandInput;

public class PaymentFactory {
    public static Payment createPayment(String paymentType, CommandInput input, String strategy) {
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
