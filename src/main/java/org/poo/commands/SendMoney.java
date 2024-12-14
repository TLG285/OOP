package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;
import java.util.List;

public class SendMoney {
    public static void sendMoney(ArrayList<User> users, CommandInput input, ExchangeRate exchangeRates) {
        Account account = new Account();
        Account receiver = new Account();
        String accountIBAN = input.getAccount();
        String receiverIBAN = input.getReceiver();
        User currentUser = new User();
        for (User user : users) {
            for (Account ac : user.getAccounts()) {
                if (ac.getIBAN().equals(accountIBAN)) {
                    currentUser = user;
                    account = ac;
                }
                if (ac.getIBAN().equals(receiverIBAN) || ac.getAlias().equals(receiverIBAN)) {
                    receiver = ac;
                }
            }

        }
        //iteram prin useri si cautam user-ul care are alias-ul corespunzator in cazul in
        //care account sau receiver nu a fost gasit
        if (account.getCurrency() == null || receiver.getCurrency() == null) {
            return;
        }
        double conversionRate = exchangeRates.findExchangeRate(account.getCurrency(), receiver.getCurrency());
        double conversionAmount = input.getAmount() * conversionRate;
        //trebuie sa verific daca se poate trimite suma de bani
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode sendInfo = mapper.createObjectNode();
        if (account.getBalance() - input.getAmount() >= 0) {
            account.removeFunds(input.getAmount());
            receiver.addFunds(conversionAmount);
            if (account.getIBAN().equals(accountIBAN)) {
                sendInfo.put("amount", CreateCommands.createStringAmount(input.getAmount(), account.getCurrency()));
                sendInfo.put("description", input.getDescription());
                sendInfo.put("receiverIBAN", input.getReceiver());
                sendInfo.put("senderIBAN", input.getAccount());
                sendInfo.put("timestamp", input.getTimestamp());
                sendInfo.put("transferType", "sent");
                currentUser.getTransactions().add(sendInfo);
            }

        } else {
            sendInfo.put("description", "Insufficient funds");
            sendInfo.put("timestamp", input.getTimestamp());
            currentUser.getTransactions().add(sendInfo);
        }
    }

    public static ObjectNode spiltPayment(ArrayList<User> users, CommandInput input, ExchangeRate exchangeRates) {
        double forEachAmount = input.getAmount() / input.getAccounts().size();
        List<String> accountsIBAN = input.getAccounts();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                for (String accountIBAN : accountsIBAN) {
                    if (account.getIBAN().equals(accountIBAN)
                            && account.getBalance() < forEachAmount) {
                        System.out.println("splitPayment nu poate avea loc \n" + input.getTimestamp());
                        return null;
                    }
                }
            }
        }
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                double forEachExchanged = 0;
                for (String accountIBAN : accountsIBAN) {
                    if (account.getIBAN().equals(accountIBAN)) {
                        double rate = exchangeRates.findExchangeRate(input.getCurrency(), account.getCurrency());
                        forEachExchanged = forEachAmount * rate;
                        account.setBalance(account.getBalance() - forEachExchanged);
                        ObjectNode splitPaymentDetails = new ObjectMapper().createObjectNode();
                        splitPaymentDetails.put("amount", forEachAmount);
                        splitPaymentDetails.put("currency", input.getCurrency());
                        splitPaymentDetails.put("description", CreateCommands.createStringSplit(input.getAmount(), input.getCurrency()));
                        ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
                        for (String accountInput : input.getAccounts()) {
                            involvedAccounts.add(accountInput);
                        }
                        splitPaymentDetails.put("involvedAccounts", involvedAccounts);
                        splitPaymentDetails.put("timestamp", input.getTimestamp());
                        user.getTransactions().add(splitPaymentDetails);
                    }
                }

            }
        }

        return null;
    }

    public static void sendMoneyByIban() {

    }

    public static void checkMoneyBallance() {

    }
}
