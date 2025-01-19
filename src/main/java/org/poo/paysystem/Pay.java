package org.poo.paysystem;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
import org.poo.cashback.CashBackFactory;
import org.poo.commands.ExchangeRate;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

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
     * @param user          the user initiating the payment.
     * @param commandInput  the payment details including card number, amount, and currency.
     * @param output        the ArrayNode to store payment responses or errors.
     * @param exchangeRates the exchange rate handler for currency conversion.
     */
    public static void payOnline(final User user, final Commerciant commerciant,
                                 final CommandInput commandInput, final ArrayNode output,
                                 final ExchangeRate exchangeRates) {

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
                        Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                        assert currentPlan != null;
                        double amountInRon = commandInput.getAmount()
                                * exchangeRates.findExchangeRate(commandInput.getCurrency(),
                                "RON");
                        double commisionRate = currentPlan.getCommision(amountInRon);
                        double commision = exchangedAmount * commisionRate;
                        account.removeFunds(exchangedAmount + commision);
                        ObjectNode response = new ObjectMapper().createObjectNode();
                        response.put("timestamp", commandInput.getTimestamp());
                        response.put("description", "Card payment");
                        response.put("amount", exchangedAmount);
                        response.put("commerciant", commandInput.getCommerciant());
                        user.getTransactions().add(response);
                        account.getAccountTransaction().add(response);
                        double cashbackRate = CashBackFactory.createCashBack(
                                commerciant.getCashBackStrategy(), user, account,
                                commerciant);
                        double cashback = exchangedAmount * cashbackRate;
                        account.addFunds(cashback);
                        if (card.getClass().equals(OneTimeCard.class)) {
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

                    if (card.isActive()) {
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


    /**
     * @param card         The card used for the transaction.
     * @param account      The account from which the payment is being made.
     * @param commandInput The details of the payment command, including amount,
     *                     currency, and timestamp.
     */
    public static void businessPayOnline(final Card card, final Account account,
                                         final CommandInput commandInput) {
        ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
        double rate = exchangeRates.findExchangeRate(commandInput.getCurrency(),
                account.getCurrency());
        User owner = account.getOwner();
        double exchangedAmount = commandInput.getAmount() * rate;
        User payingUser = FindCommands.findUserByEmail(commandInput.getEmail(),
                BankingInfo.getUsers());
        if (account.getBalance() - exchangedAmount < 0) {
            ObjectNode response = new ObjectMapper().createObjectNode();
            response.put("timestamp", commandInput.getTimestamp());
            response.put("description", "Insufficient funds");
        }
        if (account.getBalance() - exchangedAmount
                >= account.getMinBalance() && !card.isFrozen()) {
            double amountInRon = commandInput.getAmount()
                    * BankingInfo.getExchangeRates().findExchangeRate(commandInput.getCurrency(),
                    "RON");
            if (owner.getEmail().equals(commandInput.getEmail())
                    || account.getManagers().contains(payingUser)) {
                authorisedPay(card, account, commandInput, owner, exchangeRates, exchangedAmount);
            } else if (account.getEmployees().contains(payingUser)
                    && account.getSpendingLimit() >= amountInRon) {
                authorisedPay(card, account, commandInput, owner, exchangeRates, exchangedAmount);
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
            owner.getTransactions().add(response);
            account.getAccountTransaction().add(response);
            return;
        }
        if (card.isActive()) {
            return;
        }
    }

    private static void authorisedPay(final Card card, final Account account,
                                      final CommandInput commandInput, final User owner,
                                      final ExchangeRate exchangeRates,
                                      final double exchangedAmount) {
        Plan currentPlan = ServicePlanFactory.createPlan(owner.getCurrentPlanType());
        assert currentPlan != null;
        double amountInRon = commandInput.getAmount()
                * exchangeRates.findExchangeRate(commandInput.getCurrency(), "RON");
        double commisionRate = currentPlan.getCommision(amountInRon);
        double commision = exchangedAmount * commisionRate;
        account.removeFunds(exchangedAmount + commision);
        ObjectNode response = new ObjectMapper().createObjectNode();
        response.put("timestamp", commandInput.getTimestamp());
        response.put("description", "Card payment");
        response.put("amount", exchangedAmount);
        response.put("commerciant", commandInput.getCommerciant());
        owner.getTransactions().add(response);
        account.getAccountTransaction().add(response);
        if (account.getAccountSpendings().containsKey(commandInput.getEmail())) {
            account.getAccountSpendings().put(commandInput.getEmail(), exchangedAmount
                    + account.getAccountSpendings().get(commandInput.getEmail()));
        } else {
            account.getAccountSpendings().put(commandInput.getEmail(), exchangedAmount);
        }
        Commerciant commerciant =
                BankingInfo.getCommerciants().get(commandInput.getCommerciant());
        double cashbackRate = CashBackFactory.createCashBack(commerciant.getCashBackStrategy(),
                owner, account, commerciant);
        double cashback = exchangedAmount * cashbackRate;
        account.addFunds(cashback);
        if (card.getClass().equals(OneTimeCard.class)) {
            ObjectNode destroyCardNotify = new ObjectMapper().createObjectNode();
            destroyCardNotify.put("account", account.getIban());
            destroyCardNotify.put("card", card.getCardNumber());
            destroyCardNotify.put("cardHolder", owner.getEmail());
            destroyCardNotify.put("description", "The card has been destroyed");
            destroyCardNotify.put("timestamp", commandInput.getTimestamp());
            owner.getTransactions().add(destroyCardNotify);
            account.getAccountTransaction().add(destroyCardNotify);
            card.generateNewCard();
            ObjectNode createCardNotify = new ObjectMapper().createObjectNode();
            createCardNotify.put("account", account.getIban());
            createCardNotify.put("card", card.getCardNumber());
            createCardNotify.put("cardHolder", owner.getEmail());
            createCardNotify.put("description", "New card created");
            createCardNotify.put("timestamp", commandInput.getTimestamp());
            owner.getTransactions().add(createCardNotify);
            account.getAccountTransaction().add(createCardNotify);
        }

    }

}
