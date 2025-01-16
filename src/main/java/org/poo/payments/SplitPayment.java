package org.poo.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.commands.ExchangeRate;
import org.poo.commands.SortCommands;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.TreeMap;

public class SplitPayment {

//am folosit factory si strategy pentru split payment

    public static TreeMap<String, Account> mapAccounts(List<String> accountsIBAN, ArrayList<User> users) {
        TreeMap<String, Account> accountsMap = new TreeMap<>();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (accountsIBAN.contains(account.getIban())) {
                    accountsMap.put(account.getIban(), account);
                }
            }
        }
        return accountsMap;
    }

    public static TreeMap<String, User> mapUsers(List<String> accountsIBAN, ArrayList<User> users) {
        TreeMap<String, User> usersMap = new TreeMap<>();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (accountsIBAN.contains(account.getIban())) {
                    usersMap.put(account.getIban(), user);
                }
            }
        }
        return usersMap;
    }


    public static class EqualSplitPayment {
        public void execute(Payment input) {
            ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
            ArrayList<User> users = BankingInfo.getUsers();
            double forEachAmount = input.getAmount() / input.getAccounts().size();
            List<String> accountsIBAN = input.getAccounts();
            TreeMap<String, User> usersMap = mapUsers(accountsIBAN, users);
            TreeMap<String, Account> accountsMap = mapAccounts(accountsIBAN, users);
            // verificam daca este un cont care nu poate sa efectueze plata,
            // daca are balanta prea mica returnam o eroare la out
            for (String accountIBAN : accountsIBAN) {
                Account account = accountsMap.get(accountIBAN);
                User user = usersMap.get(accountIBAN);
                double rate = exchangeRates.findExchangeRate(input.getCurrency(), account.getCurrency());
                double forEachExchanged = forEachAmount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = forEachExchanged * commissionRate;
                if (account.getBalance() < forEachExchanged + commission) {
                    handleInsufficientFunds(input, account.getIban(), forEachAmount);
                    return;
                }
            }

            for (String accountIBAN : accountsIBAN) {
                Account account = accountsMap.get(accountIBAN);
                User user = usersMap.get(accountIBAN);
                double rate = exchangeRates.findExchangeRate(input.getCurrency(), account.getCurrency());
                double forEachExchanged = forEachAmount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = input.getAmount() * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = forEachExchanged * commissionRate;
                account.removeFunds(forEachExchanged + commission);
            }
            recordTransaction(input);
        }


        private void handleInsufficientFunds(Payment input, String problemIBAN, Double amount) {
            // Logică pentru gestionarea fondurilor insuficiente
            ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
            splitPaymentDescription.put("amount", amount);
            splitPaymentDescription.put("currency", input.getCurrency());
            splitPaymentDescription.put("description", "Split payment of " + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            splitPaymentDescription.put("error", "Account " + problemIBAN + " has insufficient funds for a split payment.");
            ArrayNode accountsList = new ObjectMapper().createArrayNode();
            for (String accountIBAN : input.getAccounts()) {
                accountsList.add(accountIBAN);
            }
            splitPaymentDescription.put("involvedAccounts", accountsList);
            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String IBAN : input.getAccounts()) {
                User user = FindCommands.findUserByIBANAndUsers(IBAN, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIBANAndAccounts(IBAN, user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(account.getAccountTransaction()));
            }
        }

        private void recordTransaction(Payment input) {
            // Înregistrarea tranzacției în cont și pentru utilizator
            if (input == null) {
                return;
            }
            ObjectNode ecualPaymentDescription = new ObjectMapper().createObjectNode();

            ecualPaymentDescription.put("amount", input.getAmount());
            ecualPaymentDescription.put("currency", input.getCurrency());
            ecualPaymentDescription.put("description", "Split payment of " + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIBAN : input.getAccounts()) {
                involvedAccounts.add(accountIBAN);
            }
            ecualPaymentDescription.put("involvedAccounts", involvedAccounts);

            ecualPaymentDescription.put("splitPaymentType", input.getType());
            ecualPaymentDescription.put("timestamp", input.getTimestamp());
            for (String IBAN : input.getAccounts()) {
                User user = FindCommands.findUserByIBANAndUsers(IBAN, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIBANAndAccounts(IBAN, user.getAccounts());
                user.getTransactions().add(ecualPaymentDescription);
                account.getAccountTransaction().add(ecualPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(account.getAccountTransaction()));

            }
        }
    }

    public static class CustomSplitPayment {

        public void execute(Payment input) {
            // Logică pentru custom split payment
            ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
            ArrayList<User> users = BankingInfo.getUsers();
            HashMap<String, Double> customSplitPayments = getCustomSplitHashMap(input.getAccounts(), input.getAmounts());
            String fromCurrency = input.getCurrency();
            List<String> accountsIBAN = input.getAccounts();
            TreeMap<String, User> usersMap = mapUsers(accountsIBAN, users);
            TreeMap<String, Account> accountsMap = mapAccounts(accountsIBAN, users);
            for (String accountIBAN : accountsIBAN) {
                Double amount = customSplitPayments.get(accountIBAN);
                Account account = accountsMap.get(accountIBAN);
                User user = usersMap.get(accountIBAN);
                Double rate = exchangeRates.findExchangeRate(fromCurrency, account.getCurrency());
                Double accountExchangedAmount = amount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = amount * exchangeRates.findExchangeRate(input.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = accountExchangedAmount * commissionRate;
                if (account.getBalance() < accountExchangedAmount + commission) {
                    handleInsufficientFunds(input, account.getIban());
                    return;
                }
            }
            for (String accountIBAN : accountsIBAN) {
                Double amount = customSplitPayments.get(accountIBAN);
                Account account = accountsMap.get(accountIBAN);
                User user = usersMap.get(accountIBAN);
                Double rate = exchangeRates.findExchangeRate(fromCurrency, account.getCurrency());
                Double accountExchangedAmount = amount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = amount * exchangeRates.findExchangeRate(input.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = accountExchangedAmount * commissionRate;
                account.removeFunds(accountExchangedAmount + commission);
            }
            recordTransaction(input);
        }

        private static HashMap<String, Double> getCustomSplitHashMap(List<String> accountsIBAN, List<Double> values) {
            HashMap<String, Double> customSplitHashMap = new HashMap<>();
            for (int i = 0; i < accountsIBAN.size(); i++) {
                customSplitHashMap.put(accountsIBAN.get(i), values.get(i));
            }
            return customSplitHashMap;
        }

        private void handleInsufficientFunds(Payment input, String problemIBAN) {
            // Logică pentru gestionarea fondurilor insuficiente
            if (input == null) {
                return;
            }
            ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
            ArrayNode amountForUsers = new ObjectMapper().createArrayNode();
            for (Double amount : input.getAmounts()) {
                amountForUsers.add(amount);
            }
            splitPaymentDescription.put("amountForUsers", amountForUsers);
            splitPaymentDescription.put("currency", input.getCurrency());
            splitPaymentDescription.put("description", "Split payment of " + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            splitPaymentDescription.put("error", "Account " + problemIBAN + " has insufficient funds for a split payment.");
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIBAN : input.getAccounts()) {
                involvedAccounts.add(accountIBAN);
            }
            splitPaymentDescription.put("involvedAccounts", involvedAccounts);

            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String IBAN : input.getAccounts()) {
                User user = FindCommands.findUserByIBANAndUsers(IBAN, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIBANAndAccounts(IBAN, user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(account.getAccountTransaction()));

            }
        }

        private void recordTransaction(Payment input) {
            // Înregistrarea tranzacției în cont și pentru utilizator
            if (input == null) {
                return;
            }
            ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
            ArrayNode amountForUsers = new ObjectMapper().createArrayNode();
            for (Double amount : input.getAmounts()) {
                amountForUsers.add(amount);
            }
            splitPaymentDescription.put("amountForUsers", amountForUsers);
            splitPaymentDescription.put("currency", input.getCurrency());
            splitPaymentDescription.put("description", "Split payment of " + String.format("%.2f", input.getAmount()) + " RON");
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIBAN : input.getAccounts()) {
                involvedAccounts.add(accountIBAN);
            }
            splitPaymentDescription.put("involvedAccounts", involvedAccounts);

            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String IBAN : input.getAccounts()) {
                User user = FindCommands.findUserByIBANAndUsers(IBAN, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIBANAndAccounts(IBAN, user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(account.getAccountTransaction()));

            }
        }
    }

    public static void splitPayment(final CommandInput input, final ExchangeRate exchangeRates) {
        String strategy = input.getSplitPaymentType();
        Payment payment = PaymentFactory.createPayment(input.getSplitPaymentType(), input, strategy);
        BankingInfo.getPayments().add(payment);
        ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
    }

    public static class SplitPaymentStrategyFactory {
        public static void executeStrategy(Payment payment) {
            String type = payment.getType();
            switch (type) {
                case "equal":
                    new EqualSplitPayment().execute(payment);
                    break;
                case "custom":
                    new CustomSplitPayment().execute(payment);
                    break;
                default:
                    System.out.println("Unknown split payment type: " + type);
            }
        }
    }
}
