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
//am folosit factory si strategy pentru split payment

public final class SplitPayment {
    private SplitPayment() {
        throw new IllegalAccessError("Utility class");
    }

    /**
     * Maps a list of IBANs to their corresponding Account objects.
     *
     * @param accountsIban List of IBANs to map.
     * @param users        List of all users in the system.
     * @return A TreeMap where the key is the IBAN and the value is the corresponding Account.
     */
    public static TreeMap<String, Account> mapAccounts(final List<String> accountsIban,
                                                       final ArrayList<User> users) {
        TreeMap<String, Account> accountsMap = new TreeMap<>();
        for (User user : users) {
            for (Account account : user.getAccounts()) {
                if (accountsIban.contains(account.getIban())) {
                    accountsMap.put(account.getIban(), account);
                }
            }
        }
        return accountsMap;
    }

    /**
     * Maps a list of IBANs to their corresponding User objects.
     *
     * @param accountsIBAN List of IBANs to map.
     * @param users        List of all users in the system.
     * @return A TreeMap where the key is the IBAN and the value is the corresponding User.
     */
    public static TreeMap<String, User> mapUsers(final List<String> accountsIBAN,
                                                 final ArrayList<User> users) {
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


    public static final class EqualSplitPayment {


        /**
         * Executes an equal split payment.
         *
         * @param input The payment details, including amount, accounts, and currency.
         */
        public void execute(final Payment input) {
            ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
            ArrayList<User> users = BankingInfo.getUsers();
            double forEachAmount = input.getAmount() / input.getAccounts().size();
            List<String> accountsIBAN = input.getAccounts();
            TreeMap<String, User> usersMap = mapUsers(accountsIBAN, users);
            TreeMap<String, Account> accountsMap = mapAccounts(accountsIBAN, users);
            for (String accountIBAN : accountsIBAN) {
                Account account = accountsMap.get(accountIBAN);
                User user = usersMap.get(accountIBAN);
                double rate = exchangeRates.findExchangeRate(
                        input.getCurrency(), account.getCurrency());
                double forEachExchanged = forEachAmount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = input.getAmount()
                        * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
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
                double rate = exchangeRates.findExchangeRate(
                        input.getCurrency(), account.getCurrency());
                double forEachExchanged = forEachAmount * rate;
                Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
                double amountInRon = input.getAmount()
                        * exchangeRates.findExchangeRate(account.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = forEachExchanged * commissionRate;
                account.removeFunds(forEachExchanged + commission);
            }
            recordTransaction(input,forEachAmount);
        }

        /**
         * Handles cases where an account has insufficient funds for a split payment.
         *
         * @param input       The payment details.
         * @param problemIban The IBAN of the account with insufficient funds.
         * @param amount      The amount attempted to be split.
         */
        private void handleInsufficientFunds(final Payment input, final String problemIban,
                                             final Double amount) {
            // Logică pentru gestionarea fondurilor insuficiente
            ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
            splitPaymentDescription.put("amount", amount);
            splitPaymentDescription.put("currency", input.getCurrency());
            splitPaymentDescription.put("description", "Split payment of "
                    + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            splitPaymentDescription.put("error", "Account "
                    + problemIban + " has insufficient funds for a split payment.");
            ArrayNode accountsList = new ObjectMapper().createArrayNode();
            for (String accountIban : input.getAccounts()) {
                accountsList.add(accountIban);
            }
            splitPaymentDescription.put("involvedAccounts", accountsList);
            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String iban : input.getAccounts()) {
                User user = FindCommands.findUserByIbanAndUsers(iban, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIbanAndAccounts(iban,
                        user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(
                        account.getAccountTransaction()));
            }
        }

        /**
         * Records a successful split payment transaction in all involved accounts and users.
         *
         * @param input The payment details.
         */
        private void recordTransaction(final Payment input,double amount) {
            if (input == null) {
                return;
            }
            ObjectNode ecualPaymentDescription = new ObjectMapper().createObjectNode();

            ecualPaymentDescription.put("amount",amount);
            ecualPaymentDescription.put("currency", input.getCurrency());
            ecualPaymentDescription.put("description", "Split payment of "
                    + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIBAN : input.getAccounts()) {
                involvedAccounts.add(accountIBAN);
            }
            ecualPaymentDescription.put("involvedAccounts", involvedAccounts);

            ecualPaymentDescription.put("splitPaymentType", input.getType());
            ecualPaymentDescription.put("timestamp", input.getTimestamp());
            for (String iban : input.getAccounts()) {
                User user = FindCommands.findUserByIbanAndUsers(iban, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIbanAndAccounts(
                        iban, user.getAccounts());
                user.getTransactions().add(ecualPaymentDescription);
                account.getAccountTransaction().add(ecualPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(
                        account.getAccountTransaction()));

            }
        }
    }

    /**
     * Custom split payment strategy. Allows specifying individual payment amounts for each account.
     */
    public static class CustomSplitPayment {
        /**
         * Executes a custom split payment.
         *
         * @param input The payment details, including amounts, accounts, and currency.
         */
        public void execute(final Payment input) {
            // Logică pentru custom split payment
            ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
            ArrayList<User> users = BankingInfo.getUsers();
            HashMap<String, Double> customSplitPayments = getCustomSplitHashMap(
                    input.getAccounts(), input.getAmounts());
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
                double amountInRon = amount * exchangeRates.findExchangeRate(
                        input.getCurrency(), "RON");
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
                double amountInRon = amount * exchangeRates.findExchangeRate(
                        input.getCurrency(), "RON");
                double commissionRate = currentPlan.getCommision(amountInRon);
                double commission = accountExchangedAmount * commissionRate;
                account.removeFunds(accountExchangedAmount + commission);
            }
            recordTransaction(input);
        }

        private static HashMap<String, Double> getCustomSplitHashMap(
                final List<String> accountsIBAN, final List<Double> values) {
            HashMap<String, Double> customSplitHashMap = new HashMap<>();
            for (int i = 0; i < accountsIBAN.size(); i++) {
                customSplitHashMap.put(accountsIBAN.get(i), values.get(i));
            }
            return customSplitHashMap;
        }

        /**
         * Handles cases where an account has insufficient funds for a custom split payment.
         *
         * @param input       The payment details.
         * @param problemIBAN The IBAN of the account with insufficient funds.
         */
        private void handleInsufficientFunds(final Payment input, final String problemIBAN) {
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
            splitPaymentDescription.put("description", "Split payment of "
                    + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
            splitPaymentDescription.put("error", "Account "
                    + problemIBAN + " has insufficient funds for a split payment.");
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIban : input.getAccounts()) {
                involvedAccounts.add(accountIban);
            }
            splitPaymentDescription.put("involvedAccounts", involvedAccounts);

            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String iban : input.getAccounts()) {
                User user = FindCommands.findUserByIbanAndUsers(iban, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIbanAndAccounts(iban,
                        user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(
                        account.getAccountTransaction()));

            }
        }

        /**
         * Records a successful custom split payment transaction in all involved accounts and users.
         *
         * @param input The payment details.
         */
        private void recordTransaction(final Payment input) {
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
            splitPaymentDescription.put("description",
                    "Split payment of " + String.format("%.2f", input.getAmount()) + " RON");
            ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
            for (String accountIban : input.getAccounts()) {
                involvedAccounts.add(accountIban);
            }
            splitPaymentDescription.put("involvedAccounts", involvedAccounts);

            splitPaymentDescription.put("splitPaymentType", input.getType());
            splitPaymentDescription.put("timestamp", input.getTimestamp());
            for (String iban : input.getAccounts()) {
                User user = FindCommands.findUserByIbanAndUsers(iban, BankingInfo.getUsers());
                assert user != null;
                Account account = FindCommands.findAccountByIbanAndAccounts(iban,
                        user.getAccounts());
                user.getTransactions().add(splitPaymentDescription);
                account.getAccountTransaction().add(splitPaymentDescription);
                user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
                account.setAccountTransaction(SortCommands.sortJsonByTimestamp(
                        account.getAccountTransaction()));

            }
        }
    }

    /**
     * Initiates a split payment based on the type provided in the command input.
     *
     * @param input         The command input containing payment details and type.
     * @param exchangeRates The exchange rates used for currency conversion.
     */
    public static void splitPayment(final CommandInput input, final ExchangeRate exchangeRates) {
        String strategy = input.getSplitPaymentType();
        Payment payment = PaymentFactory.createPayment(input.getSplitPaymentType(),
                input, strategy);
        BankingInfo.getPayments().add(payment);
        ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
    }

    public static class SplitPaymentStrategyFactory {

        /**
         * Executes the appropriate split payment strategy based on the payment type.
         *
         * @param payment The payment details, including type and involved accounts.
         */
        public static void executeStrategy(final Payment payment) {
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
