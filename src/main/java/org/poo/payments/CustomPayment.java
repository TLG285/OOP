package org.poo.payments;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommandInput;

import java.util.List;

@Getter
@Setter
public class CustomPayment extends Payment {
    List<Double> amounts;

    public CustomPayment(CommandInput input, String strategy) {
        super(input, strategy);
        this.amounts = input.getAmountForUsers();

    }
}
