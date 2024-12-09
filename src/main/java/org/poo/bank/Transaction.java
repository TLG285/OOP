package org.poo.bank;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Transaction {
    int timestamp;
    String description;
    String senderIBAN;
    String receiverIBAN;
    double amount;
    String transferType;

}
