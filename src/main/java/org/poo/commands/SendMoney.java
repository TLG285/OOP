package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.cashback.CashBackFactory;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.ArrayList;
import java.util.HashMap;


public final class SendMoney {
    private SendMoney() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Transfers money between two accounts, converting the amount based on exchange rates.
     * Records transactions for both the sender and receiver.
     *
     * @param users         the list of users with accounts to search through
     * @param input         the details of the money transfer
     * @param exchangeRates the service used to find exchange rates for currency conversion
     */

    public static void sendMoney(final ArrayList<User> users, final CommandInput input,
                                 final ExchangeRate exchangeRates,
                                 final HashMap<String, Commerciant> commerciantInputHashMap,
                                 final ArrayNode output) {
        Account account = null;
        Account receiver = null;
        String accountIBAN = input.getAccount();
        String receiverIBAN = input.getReceiver();
        User currentUser = new User();
        User receiverUser = new User();
        for (User user : users) {
            for (Account ac : user.getAccounts()) {
                if (ac.getIban().equals(accountIBAN)) {
                    currentUser = user;
                    account = ac;
                }
                if (ac.getIban().equals(receiverIBAN)
                        || ac.getAlias().equals(receiverIBAN)) {
                    receiverUser = user;
                    receiver = ac;
                }
            }
        }
        Commerciant commerciantReceiver = null;
        if (receiver == null) {
            for (String key : BankingInfo.getCommerciants().keySet()) {
                Commerciant commerciant = BankingInfo.getCommerciants().get(key);
                if (commerciant.getAccount().equals(receiverIBAN)) {
                    commerciantReceiver = commerciant;
                    break;
                }
            }
            if (commerciantReceiver == null) {
                ObjectNode sendMoney = new ObjectMapper().createObjectNode();
                sendMoney.put("command", "sendMoney");
                ObjectNode outputDetails = new ObjectMapper().createObjectNode();
                outputDetails.put("description", "User not found");
                outputDetails.put("timestamp", input.getTimestamp());
                sendMoney.put("output", outputDetails);
                sendMoney.put("timestamp", input.getTimestamp());
                output.add(sendMoney);
                return;
            }
        }
        if (commerciantReceiver != null) {
            sendMoneyToCommerciant(currentUser, account, input, exchangeRates,
                    commerciantReceiver, output);
            return;
        }
        if (account == null || receiver == null) {
            ObjectNode sendMoney = new ObjectMapper().createObjectNode();
            sendMoney.put("command", "sendMoney");
            ObjectNode outputDetails = new ObjectMapper().createObjectNode();
            outputDetails.put("description", "User not found");
            outputDetails.put("timestamp", input.getTimestamp());
            sendMoney.put("output", outputDetails);
            sendMoney.put("timestamp", input.getTimestamp());
            output.add(sendMoney);
            return;
        }
        double conversionRate =
                exchangeRates.findExchangeRate(account.getCurrency(), receiver.getCurrency());
        double conversionAmount = input.getAmount() * conversionRate;
        //trebuie sa verific daca se poate trimite suma de bani
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode sendInfo = mapper.createObjectNode();
        ObjectNode receiveInfo = mapper.createObjectNode();
        Plan currentPlan = ServicePlanFactory.createPlan(currentUser.getCurrentPlanType());
        assert currentPlan != null;
        double amountInRon = input.getAmount()
                * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
        double commisionRate = currentPlan.getCommision(amountInRon);
        double commision = input.getAmount() * commisionRate;
        if (account.getBalance() - input.getAmount() - commision >= 0) {
            account.removeFunds(input.getAmount() + commision);
            receiver.addFunds(conversionAmount);
            if (account.getIban().equals(accountIBAN)) {
                sendInfo.put("amount",
                        CreateCommands.createStringAmount(input.getAmount(),
                                account.getCurrency()));
                sendInfo.put("description", input.getDescription());
                sendInfo.put("receiverIBAN", input.getReceiver());
                sendInfo.put("senderIBAN", input.getAccount());
                sendInfo.put("timestamp", input.getTimestamp());
                sendInfo.put("transferType", "sent");
                currentUser.getTransactions().add(sendInfo);
                account.getAccountTransaction().add(sendInfo);
            }
            if (receiver.getIban().equals(receiverIBAN)) {
                receiveInfo.put("amount",
                        CreateCommands.createStringAmount(conversionAmount,
                                receiver.getCurrency()));
                receiveInfo.put("description", input.getDescription());
                receiveInfo.put("receiverIBAN", input.getReceiver());
                receiveInfo.put("senderIBAN", input.getAccount());
                receiveInfo.put("timestamp", input.getTimestamp());
                receiveInfo.put("transferType", "received");
                receiverUser.getTransactions().add(receiveInfo);
                receiver.getAccountTransaction().add(receiveInfo);
            }

        } else {
            sendInfo.put("description", "Insufficient funds");
            sendInfo.put("timestamp", input.getTimestamp());
            currentUser.getTransactions().add(sendInfo);
            account.getAccountTransaction().add(sendInfo);
        }
    }
    /**
     * Sends money from the user's account to the commercant's account.
     * It checks for sufficient funds, calculates the commission,
     * and updates the transaction history.
     *
     * @param user The user initiating the transaction.
     * @param account The user's account.
     * @param input The details of the transaction.
     * @param exchangeRates The exchange rate service for currency conversions.
     * @param commerciant The commercant receiving the money.
     * @param output The output array for transaction details.
     */
    public static void sendMoneyToCommerciant(final User user, final Account account,
                            final CommandInput input, final ExchangeRate exchangeRates,
                            final Commerciant commerciant, final ArrayNode output) {
        String accountIBAN = input.getAccount();
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode sendInfo = mapper.createObjectNode();
        Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
        assert currentPlan != null;
        double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(
                account.getCurrency(), "RON");
        double commisionRate = currentPlan.getCommision(amountInRon);
        double commision = input.getAmount() * commisionRate;
        if (account.getBalance() - input.getAmount() - commision >= 0) {
            account.removeFunds(input.getAmount() + commision);
            if (account.getIban().equals(accountIBAN)) {
                sendInfo.put("amount",
                        CreateCommands.createStringAmount(input.getAmount(),
                                account.getCurrency()));
                sendInfo.put("description", input.getDescription());
                sendInfo.put("receiverIBAN", input.getReceiver());
                sendInfo.put("senderIBAN", input.getAccount());
                sendInfo.put("timestamp", input.getTimestamp());
                sendInfo.put("transferType", "sent");
                user.getTransactions().add(sendInfo);
                account.getAccountTransaction().add(sendInfo);
                double cashbackRate = CashBackFactory.createCashBack(
                        commerciant.getCashBackStrategy(), user, account,
                        commerciant);
                double cashback = input.getAmount()  * cashbackRate;
                account.addFunds(cashback);
            }
        } else {
            sendInfo.put("description", "Insufficient funds");
            sendInfo.put("timestamp", input.getTimestamp());
            user.getTransactions().add(sendInfo);
            account.getAccountTransaction().add(sendInfo);
        }
    }
}
