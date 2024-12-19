package org.poo.paysystem;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
<<<<<<< HEAD
=======
import org.poo.commands.CreateCommands;
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
import org.poo.commands.ExchangeRate;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

public final class Pay {
    private Pay() {
        throw new UnsupportedOperationException("Utility class");
    }
    /**
     * Processes an online payment request by validating the user's card, converting currency,
     * and performing necessary balance checks. Handles insufficient funds, frozen cards,
     * and special actions for one-time cards (e.g., replacement after use).
     *
     * @param user            the user initiating the payment.
     * @param commandInput    the payment details including card number, amount, and currency.
     * @param output          the ArrayNode to store payment responses or errors.
     * @param exchangeRates   the exchange rate handler for currency conversion.
     */
    public static void payOnline(final User user, final CommandInput commandInput,
                        final ArrayNode output, final ExchangeRate exchangeRates) {

        ArrayList<Account> accounts = user.getAccounts();
        for (Account account : accounts) {
            for (Card card : account.getCards()) {
                if (card.getCardNumber().equals(commandInput.getCardNumber())) {
                    double rate = exchangeRates.findExchangeRate(commandInput.getCurrency(),
                                    account.getCurrency());
                    double exchangedAmount = commandInput.getAmount() * rate;
                    if (account.getBalance() - exchangedAmount < 0) {
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "Insufficient funds");
                        user.getTransactions().add(response);
                    }
                    if (account.getBalance() - exchangedAmount
                            >= account.getMinBalance() && !card.isFrozen()) {
                        account.removeFunds(exchangedAmount);
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        double amount = CreateCommands.createFormatAmount(exchangedAmount);
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "Card payment");
                        response.put("amount", exchangedAmount);
                        response.put("commerciant", commandInput.getCommerciant());
                        user.getTransactions().add(response);
                        account.getAccountTransaction().add(response);
                        if (card.getClass().equals(OneTimeCard.class)) {
                            System.out.println("aici se schimba numarul de card boss");
                            ObjectNode destroyCardNotify = new ObjectMapper().createObjectNode();
                            destroyCardNotify.put("account", account.getIban());
                            destroyCardNotify.put("card", card.getCardNumber());
                            destroyCardNotify.put("cardHolder", user.getEmail());
                            destroyCardNotify.put("description", "The card has been destroyed");
                            destroyCardNotify.put("timestamp", commandInput.getTimestamp());
                            user.getTransactions().add(destroyCardNotify);
                            account.getAccountTransaction().add(destroyCardNotify);
                            card.generateNewCard();
                            ObjectNode createCardNotify = new ObjectMapper().createObjectNode();
                            createCardNotify.put("account", account.getIban());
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
