package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.utils.Utils;

import java.util.ArrayList;

@Getter
@Setter
public class Account {
    String IBAN;
    double balance;
    String currency;
    String type;
    ArrayList<Card> cards;
    ArrayList<Transaction> transactions;
    int timestamp;

    public Account(String currency, String type, int timestamp) {
        this.IBAN = Utils.generateIBAN();
        this.currency = currency;
        this.type = type;
        this.transactions = new ArrayList<Transaction>();
        this.cards = new ArrayList<Card>();
        this.timestamp = timestamp;
    }

    public void addCard(Card card) {
        this.cards.add(card);
    }

    public void addFunds(double funds) {
        this.balance += funds;
    }
}
