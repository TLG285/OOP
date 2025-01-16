package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.fileio.CommerciantInput;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.*;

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
                                 final ExchangeRate exchangeRates, HashMap<String, Commerciant> commerciantInputHashMap, ArrayNode output) {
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
        //iteram prin useri si cautam user-ul care are alias-ul corespunzator in cazul in
        //care account sau receiver nu a fost gasit
        Commerciant commerciantReceiver = null;
        if (receiver == null) {
            for (String Key : BankingInfo.getCommerciants().keySet()) {
                Commerciant commerciant = BankingInfo.getCommerciants().get(Key);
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
            System.out.println("exista comerciant");
            sendMoneyToCommerciant(currentUser, account, input, exchangeRates, commerciantReceiver, output);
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
        double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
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

    public static void sendMoneyToCommerciant(User currentUser, Account account, final CommandInput input, final ExchangeRate exchangeRates, Commerciant commerciant, ArrayNode output) {
        String accountIBAN = input.getAccount();
        //trebuie sa verific daca se poate trimite suma de bani
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode sendInfo = mapper.createObjectNode();
        Plan currentPlan = ServicePlanFactory.createPlan(currentUser.getCurrentPlanType());
        assert currentPlan != null;
        double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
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
                currentUser.getTransactions().add(sendInfo);
                account.getAccountTransaction().add(sendInfo);
            }
        } else {
            sendInfo.put("description", "Insufficient funds");
            sendInfo.put("timestamp", input.getTimestamp());
            currentUser.getTransactions().add(sendInfo);
            account.getAccountTransaction().add(sendInfo);
        }
    }


//    /**
//     * Processes a split payment across multiple accounts,
//     * verifying if each account has enough balance.
//     * If any account does not have sufficient funds,
//     * it records an error for the split payment.
//     *
//     * @param input         the details of the split payment, including amount and involved accounts
//     * @param exchangeRates the service used to convert the currency of the payment
//     */
//    public static void spiltPayment(final CommandInput input,
//                                    final ExchangeRate exchangeRates) {
//        ArrayList<User> users = BankingInfo.getUsers();
//        double forEachAmount = input.getAmount() / input.getAccounts().size();
//        List<String> accountsIBAN = input.getAccounts();
//        List<String> sortedAccountsIBAN = new ArrayList<>(accountsIBAN);
//        Collections.sort(sortedAccountsIBAN, Collections.reverseOrder());
//        TreeMap<String, User> usersMap = new TreeMap<>();
//        TreeMap<String, Account> accountsMap = new TreeMap<>();
//
//        //adaugam conturile si useri in HashMap-uri pentru accces mai usor
//        for (User user : users) {
//            for (Account account : user.getAccounts()) {
//                for (String accountIBAN : accountsIBAN) {
//                    if (accountIBAN.equals(account.getIban())) {
//                        accountsMap.put(accountIBAN, account);
//                        usersMap.put(accountIBAN, user);
//                    }
//                }
//            }
//        }
//        switch (input.getSplitPaymentType()) {
//            case "equal":
//                Runnable splitPaymentEqual = () -> {
//                    for (int i = accountsIBAN.size(); i > 0; i--) {
//                        String accountIBAN = accountsIBAN.get(i - 1);
//                        Account account = accountsMap.get(accountIBAN);
//                        usersMap.get(accountIBAN);
//                        double forEachExchanged;
//                        double rate = exchangeRates.findExchangeRate(input.getCurrency(),
//                                account.getCurrency());
//                        forEachExchanged = forEachAmount * rate;
//                        if (account.getBalance() < forEachExchanged) {
//                            //trebuie sa trec prin fiecare cont si sa adaug split payment
//                            ObjectNode splitPaymentDetails = new ObjectMapper().createObjectNode();
//                            splitPaymentDetails.put("amount", forEachAmount);
//                            splitPaymentDetails.put("currency", input.getCurrency());
//                            splitPaymentDetails.put("description",
//                                    CreateCommands.createStringSplitPaymentDescription(input.getAmount(),
//                                            input.getCurrency()));
//                            splitPaymentDetails.put("error",
//                                    CreateCommands.createStringSplitPaymentError(accountIBAN));
//                            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
//                            for (String addAccountIBAN : accountsIBAN) {
//                                involvedAccounts.add(addAccountIBAN);
//                            }
//                            splitPaymentDetails.put("involvedAccounts", involvedAccounts);
//                            splitPaymentDetails.put("timestamp", input.getTimestamp());
//                            addSplitPaymentDetails(accountsMap, usersMap, accountsIBAN, splitPaymentDetails);
//                            return;
//                        }
//                    }
//                    for (int i = accountsIBAN.size(); i > 0; i--) {
//                        String accountIBAN = accountsIBAN.get(i - 1);
//                        Account account = accountsMap.get(accountIBAN);
//                        User user = usersMap.get(accountIBAN);
//                        double forEachExchanged;
//                        double rate = exchangeRates.findExchangeRate(input.getCurrency(),
//                                account.getCurrency());
//                        forEachExchanged = forEachAmount * rate;
//                        Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
//                        assert currentPlan != null;
//                        double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
//                        double commisionRate = currentPlan.getCommision(amountInRon);
//                        double commision = forEachExchanged * commisionRate;
//                        account.removeFunds(forEachExchanged + commision);
//                        ObjectNode splitPaymentDetails = new ObjectMapper().createObjectNode();
//                        splitPaymentDetails.put("amount", forEachAmount);
//                        splitPaymentDetails.put("currency", input.getCurrency());
//                        splitPaymentDetails.put("description",
//                                CreateCommands.createStringSplit(input.getAmount(), input.getCurrency()));
//                        ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
//                        for (String accountInput : input.getAccounts()) {
//                            involvedAccounts.add(accountInput);
//                        }
//                        splitPaymentDetails.put("involvedAccounts", involvedAccounts);
//                        splitPaymentDetails.put("timestamp", input.getTimestamp());
//                        user.getTransactions().add(splitPaymentDetails);
//                        account.getAccountTransaction().add(splitPaymentDetails);
//                    }
//                };
//                break;
//            case "custom":
//                Runnable splitPaymentCustom = () -> {
//
//                };
//                break;
//            default:
//                System.out.println("Invalid split payment type");
//                return;
//        }
//    }
//
//
//    /**
//     * @param splitPaymentDetails this method adds the split
//     *                            payment details into account transactions and into users
//     *                            transactions
//     */
//    public static void addSplitPaymentDetails(final TreeMap<String, Account> accounts,
//                                              final TreeMap<String, User> users, final List<String> accountsIBAN,
//                                              final ObjectNode splitPaymentDetails) {
//        for (String accountIBAN : accountsIBAN) {
//            Account account = accounts.get(accountIBAN);
//            User user = users.get(accountIBAN);
//            user.getTransactions().add(splitPaymentDetails);
//            account.getAccountTransaction().add(splitPaymentDetails);
//        }
//    }
}
