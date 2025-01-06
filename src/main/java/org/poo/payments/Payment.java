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
    private List<String> initialAccounts;
    private String splitPayment;
    Double amount;
    List<Double> amounts;

    public Payment(CommandInput input, String strategy) {
        this.timestamp = input.getTimestamp();
        this.description = input.getDescription();
        this.type = input.getSplitPaymentType();
        this.currency = input.getCurrency();
        this.accounts = new ArrayList<>(input.getAccounts());
        this.initialAccounts = new ArrayList<>(input.getAccounts());
        this.splitPayment = strategy;
        this.amount = input.getAmount();
        this.amounts = input.getAmountForUsers();

    }
}
