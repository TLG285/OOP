package org.poo.payments;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommandInput;

import java.util.List;


@Getter
@Setter
public class CustomPayment extends Payment {
    private List<Double> amounts;

    /**
     * Constructs a CustomPayment object by using a custom distribution of amounts.
     *
     * @param input    the {@link CommandInput} containing the payment details
     * @param strategy the split payment strategy (e.g., "custom")
     */
    public CustomPayment(final CommandInput input, final String strategy) {
        super(input, strategy);
        this.amounts = input.getAmountForUsers();
    }
}
