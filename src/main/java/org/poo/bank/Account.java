package org.poo.bank;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.Getter;
import lombok.Setter;
import org.poo.utils.Utils;

import java.util.ArrayList;

@Getter
@Setter
public class Account {
    String alias;
    String IBAN;
    double balance;
    String currency;
    String type;
    Double interestRate;
    ArrayList<Card> cards;
    int timestamp;
    double minBalance;
    ArrayNode accountTransaction;

    public Account() {
    }

    public Account(String currency, String type, int timestamp) {
        this.IBAN = Utils.generateIBAN();
        this.currency = currency;
        this.type = type;
        this.cards = new ArrayList<Card>();
        this.timestamp = timestamp;
        this.alias = "nu_e_setat";
        minBalance = 0.0;
        interestRate = 0.0;
        accountTransaction = new ObjectMapper().createArrayNode();
    }

    public void addCard(Card card) {
        this.cards.add(card);
    }

    public void addOneTimeCard(OneTimeCard card) {
        this.cards.add(card);

    }

    public boolean checkWarning() {
        return this.balance - this.minBalance <= 30;
    }

    public void addFunds(double funds) {
        this.balance += funds;
    }

    public void removeFunds(double funds) {
        this.balance -= funds;
    }
}
