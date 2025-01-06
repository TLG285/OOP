package org.poo.payments;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommandInput;

@Getter
@Setter
public class EqualPayment extends Payment {
    Double amount;

    public EqualPayment(CommandInput input, String strategy) {
        super(input, strategy);
        this.amount = input.getAmount();
    }
}
