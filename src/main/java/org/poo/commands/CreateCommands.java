package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class CreateCommands {
    public static ObjectNode createCard(CommandInput command, ArrayList<User> users) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
            Card newCard = new Card();
            account.addCard(newCard);
            SetCommands.setCardStatus(newCard, "active");
            ObjectNode cardDetails = new ObjectMapper().createObjectNode();
            cardDetails.put("timestamp", command.getTimestamp());
            cardDetails.put("description", "New card created");
            cardDetails.put("card", account.getCards().getLast().getCardNumber());
            cardDetails.put("cardHolder", command.getEmail());
            cardDetails.put("account", command.getAccount());
            user.getTransactions().add(cardDetails);
            account.getAccountTransaction().add(cardDetails);
            return cardDetails;
        }
        return null;
    }

    public static void createOneTimeCard(CommandInput command, ArrayList<User> users) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
        OneTimeCard newOneTimeCard = new OneTimeCard();
        if (account != null) {
            account.addOneTimeCard(newOneTimeCard);
            SetCommands.setCardStatus(newOneTimeCard, "active");
            ObjectNode cardDetails = new ObjectMapper().createObjectNode();
            cardDetails.put("timestamp", command.getTimestamp());
            cardDetails.put("description", "New card created");
            cardDetails.put("card", account.getCards().getLast().getCardNumber());
            cardDetails.put("cardHolder", command.getEmail());
            cardDetails.put("account", command.getAccount());
            user.getTransactions().add(cardDetails);
            account.getAccountTransaction().add(cardDetails);
        }
    }

    public static String createStringAmount(Double amount, String unit) {
        return amount + " " + unit;
    }

    public static String createStringSplit(Double amount, String unit) {
        return "Split payment of " + amount + "0 " + unit;
    }

    public static String createStringSplitPaymentError(String IBAN) {
        return "Account " + IBAN + " has insufficient funds for a split payment.";
    }

    public static String createStringSplitPaymentDescription(double amount, String currency) {
        return "Split payment of " + amount + "0 " + currency;
    }

    public static String createStringInterestChange(double amount) {
        return "Interest rate of the account changed to " + amount;
    }
}
