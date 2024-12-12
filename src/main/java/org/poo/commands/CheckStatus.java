package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

public class CheckStatus {
    public static ObjectNode checkCardStatus(ArrayList<User> users, CommandInput input) {
        ObjectNode status = new ObjectMapper().createObjectNode();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                for (Card card : account.getCards()) {
                    if (card.getCardNumber().equals(input.getCardNumber())) {
                        if (card.isFrozen()) {
                            status.put("timestamp", input.getTimestamp());
                            status.put("description", "The card is frozen");
                            return status;
                        }
                        if (account.checkWarning()) {
                            status.put("timestamp", input.getTimestamp());
                            status.put("description", "You have reached the minimum amount of funds, the card will be frozen");
                            user.getTransactions().add(status);
                            return status;
                        }
                        if(card.getStatus().equals("active")){
                            status.put("timestamp", input.getTimestamp());
                            status.put("description", "The card is online");
                            return status;
                        }
                    }
                }
            }
        }
        return null;
    }
}
