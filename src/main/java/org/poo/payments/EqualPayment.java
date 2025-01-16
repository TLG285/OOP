package org.poo.payments;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommandInput;

@Getter
@Setter
public class EqualPayment extends Payment {
    private Double amount; // Changed visibility to private

    /**
     * Constructs an EqualPayment object by distributing the total amount equally.
     *
     * @param input    the {@link CommandInput} containing the payment details
     * @param strategy the split payment strategy (e.g., "equal")
     */
    public EqualPayment(final CommandInput input, final String strategy) { // Added `final`
        super(input, strategy);
        this.amount = input.getAmount();
    }
}
