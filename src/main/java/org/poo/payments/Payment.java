package org.poo.payments;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Payment {
    private Integer timestamp;
    private String description;
    private String type;
    private String currency;
    private List<String> accounts;
    private List<String> accountsCopy;
    private String splitPayment;
    private Double amount;
    private List<Double> amounts;

    /**
     * Constructs a Payment object using the provided input and strategy.
     *
     * @param input    the {@link CommandInput} containing the payment details
     * @param strategy the split payment strategy (e.g., "equal", "custom")
     */
    public Payment(final CommandInput input, final String strategy) { // Added `final`
        this.timestamp = input.getTimestamp();
        this.description = input.getDescription();
        this.type = input.getSplitPaymentType();
        this.currency = input.getCurrency();
        this.accounts = new ArrayList<>(input.getAccounts());
        this.accountsCopy = new ArrayList<>(input.getAccounts());
        this.splitPayment = strategy;
        this.amount = input.getAmount();
        this.amounts = input.getAmountForUsers();
    }
}
