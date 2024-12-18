package org.poo.paysystem;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
import org.poo.commands.CheckStatus;
import org.poo.commands.ExchangeRate;
import org.poo.commands.SetCommands;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

public class Pay {
    public static void payOnline(User user, CommandInput commandInput, ArrayNode output, ExchangeRate exchangeRates) {
        ArrayList<Account> accounts = user.getAccounts();
        for (Account account : accounts) {
            for (Card card : account.getCards()) {
                if (card.getCardNumber().equals(commandInput.getCardNumber())) {
                    double rate = exchangeRates.findExchangeRate(commandInput.getCurrency(), account.getCurrency());
                    double exchangedAmount = commandInput.getAmount() * rate;
                    if (account.getBalance() - exchangedAmount < 0) {
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "Insufficient funds");
                        user.getTransactions().add(response);
                    }
                    if (account.getBalance() - exchangedAmount >= account.getMinBalance() && !card.isFrozen()) {
                        account.removeFunds(exchangedAmount);
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "Card payment");
                        response.put("amount", exchangedAmount);
                        response.put("commerciant", commandInput.getCommerciant());
                        user.getTransactions().add(response);
                        account.getAccountTransaction().add(response);
                        if (card.getClass().equals(OneTimeCard.class)) {
                            System.out.println("aici se schimba numarul de card boss");
                            ObjectNode destroyCardNotify = new ObjectMapper().createObjectNode();
                            destroyCardNotify.put("account", account.getIBAN());
                            destroyCardNotify.put("card", card.getCardNumber());
                            destroyCardNotify.put("cardHolder", user.getEmail());
                            destroyCardNotify.put("description", "The card has been destroyed");
                            destroyCardNotify.put("timestamp", commandInput.getTimestamp());
                            user.getTransactions().add(destroyCardNotify);
                            account.getAccountTransaction().add(destroyCardNotify);
                            card.generateNewCard();
                            ObjectNode createCardNotify = new ObjectMapper().createObjectNode();
                            createCardNotify.put("account", account.getIBAN());
                            createCardNotify.put("card", card.getCardNumber());
                            createCardNotify.put("cardHolder", user.getEmail());
                            createCardNotify.put("description", "New card created");
                            createCardNotify.put("timestamp", commandInput.getTimestamp());
                            user.getTransactions().add(createCardNotify);
                            account.getAccountTransaction().add(createCardNotify);
                        }
                        return;
                    }

                    if (account.getBalance() - exchangedAmount < account.getMinBalance()) {
                        card.setStatus("frozen");
                    }
                    if (account.getMinBalance() == 0) {
                        card.setStatus("active");
                    }
                    if (card.isFrozen()) {
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "The card is frozen");
                        user.getTransactions().add(response);
                        account.getAccountTransaction().add(response);
                        return;
                    }
                    //cand balanta ajunge sa fie mai mica sau egala decat cea minima
                    //dam freeze la card
                    if (card.isActive()) {
                        //tranzactia a avut succes, cardul e inca activ
                        return;
                    }
                }
            }
        }
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode payError = mapper.createObjectNode();
        payError.put("command", "payOnline");
        ObjectNode payOutput = mapper.createObjectNode();
        payOutput.put("timestamp", commandInput.getTimestamp());
        payOutput.put("description", "Card not found");
        payError.set("output", payOutput);
        payError.put("timestamp", commandInput.getTimestamp());
        output.add(payError);
    }
}
