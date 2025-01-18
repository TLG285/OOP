package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.AccountFactory;
import org.poo.bank.BankingInfo;
import org.poo.bank.Card;
import org.poo.businessaccounts.BusinessAccount;
import org.poo.businessaccounts.BusinessCommands;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.fileio.CommerciantInput;
import org.poo.fileio.ObjectInput;
import org.poo.find.FindCommands;
import org.poo.payments.AcceptSplitPayment;
import org.poo.payments.Payment;
import org.poo.payments.RejectSplitPayment;
import org.poo.payments.SplitPayment;
import org.poo.paysystem.Pay;
import org.poo.report.Report;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;
import org.poo.serviceplan.ServicePlanUpgrade;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;

public final class ExecuteCommands {

    private ExecuteCommands() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Processes a series of commands on users and accounts, adding results to the output.
     *
     * @param inputData Input data containing users, exchange rates, and commands.
     * @param output    Collection where the results of command execution are added.
     */
    public static void execute(final ObjectInput inputData, final ArrayNode output) {
        ArrayList<User> users = BankingInfo.getUsers();
        users.addAll(getUsersFromInput(inputData));
        BankingInfo.initiateExchangeRate(inputData.getExchangeRates());
        ExchangeRate exchangeRates = BankingInfo.getExchangeRates();
        CommandInput[] commands = inputData.getCommands();
        HashMap<String, Commerciant> commerciantsHashMap = BankingInfo.getCommerciants();
        commerciantsHashMap.putAll(getCommerciantsFromInput(inputData));
        for (int i = 0; i < commands.length; i++) {
            // Route command to its specific handler method
            ArrayList<Payment> payments = BankingInfo.getPayments();
            CommandInput command = commands[i];
            HashMap<String, Account> accounts = BankingInfo.getBussinessAccounts();
            if (command.getTimestamp() == 197) {
                System.out.println("eroare");
            }
            switch (command.getCommand()) {
                case "printUsers" -> executePrintUsers(users, output, command);
                case "printTransactions" -> executePrintTransactions(users, output, command);
                case "createCard" -> CreateCommands.createCard(command, users);
                case "addFunds" -> AddCommands.funds(command, users);
                case "addAccount" -> executeAddAccount(users, command);
                case "deleteAccount" -> executeDeleteAccount(users, command, output);
                case "createOneTimeCard" -> CreateCommands.createOneTimeCard(command, users);
                case "deleteCard" -> handleDeleteCard(users, command);
                case "payOnline" -> executePayOnline(users, commerciantsHashMap, command,
                        output, exchangeRates);
                case "sendMoney" -> SendMoney.sendMoney(users, command, exchangeRates,
                        commerciantsHashMap, output);
                case "setAlias" -> handleSetAlias(users, command);
                case "checkCardStatus" -> handleCheckCardStatus(users, command, output);
                case "setMinimumBalance" -> handleSetMinimumBalance(users, command);
                case "splitPayment" -> SplitPayment.splitPayment(command, exchangeRates);
                case "report" -> output.add(executeReport(users, command));
                case "spendingsReport" -> output.add(executeSpendingsReport(command, users));
                case "changeInterestRate" -> handleChangeInterestRate(command, users, output);
                case "addInterest" -> InterestCommands.addInterest(command, users, output);
                case "withdrawSavings" -> executeWithdrawSavings(command,
                        users, output, exchangeRates);
                case "upgradePlan" -> ServicePlanUpgrade.upgrade(command,
                        users, output, exchangeRates);
                case "cashWithdrawal" -> executeCashWithdraw(command, users, output, exchangeRates);
                case "acceptSplitPayment" -> AcceptSplitPayment.execute(command, output);
                case "rejectSplitPayment" -> RejectSplitPayment.execute(command, output);
                case "addNewBusinessAssociate" -> BusinessCommands.addNewBusinessAssociate(command);
                case "changeSpendingLimit" -> BusinessCommands.changeSpendingLimit(command, output);
                case "changeDepositLimit" -> BusinessCommands.changeDepositLimit(command);
                case "businessReport" -> BusinessCommands.businessReport(command, output);
                default -> System.out.println("Unknown command: " + command.getCommand()
                        + " timestamp: " + command.getTimestamp());
            }
        }
    }

    private static HashMap<String, Commerciant> getCommerciantsFromInput(
            final ObjectInput inputData) {
        HashMap<String, Commerciant> commerciants = new HashMap<>();
        for (CommerciantInput input : inputData.getCommerciants()) {
            commerciants.put(input.getCommerciant(), new Commerciant(input));
        }
        return commerciants;
    }

    private static ArrayList<User> getUsersFromInput(final ObjectInput inputData) {
        ArrayList<User> users = new ArrayList<>();
        for (var userInput : inputData.getUsers()) {
            users.add(new User(userInput));
        }
        return users;
    }

    // ========================= HANDLERS FOR EACH COMMAND =========================
    private static void handleChangeInterestRate(final CommandInput command,
                                                 final ArrayList<User> users,
                                                 final ArrayNode output) {
        ObjectNode changeInterestRateOutput =
                InterestCommands.changeInterestRate(command, users);
        if (changeInterestRateOutput != null) {
            output.add(changeInterestRateOutput);
        }
    }

    private static void handleSetMinimumBalance(final ArrayList<User> users,
                                                final CommandInput command) {
        Account account =
                FindCommands.findAccountByAccountNumber(command.getAccount(), users);
        assert account != null;
        account.setMinBalance(command.getAmount());
    }

    private static void handleCheckCardStatus(final ArrayList<User> users,
                                              final CommandInput command, final ArrayNode output) {
        if (CheckStatus.checkCardStatus(users, command) == null) {
            ObjectNode cardStatus = new ObjectMapper().createObjectNode();
            cardStatus.put("command", "checkCardStatus");
            ObjectNode outputStatus = new ObjectMapper().createObjectNode();
            outputStatus.put("description", "Card not found");
            outputStatus.put("timestamp", command.getTimestamp());
            cardStatus.put("output", outputStatus);
            cardStatus.put("timestamp", command.getTimestamp());
            output.add(cardStatus);
        }
    }

    private static void handleSetAlias(final ArrayList<User> users,
                                       final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        Account account =
                FindCommands.findAccountByIbanAndAccounts(command.getAccount(),
                        user.getAccounts());
        assert account != null;
        account.setAlias(command.getAlias());
    }

    private static void handleDeleteCard(final ArrayList<User> users,
                                         final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        DeleteCommands.deleteCardByCardNumber(user,
                command.getCardNumber(), command.getTimestamp());
    }

    private static void executePrintUsers(final ArrayList<User> users,
                                          final ArrayNode output,
                                          final CommandInput command) {
        DebugCommands.printUsers(users, output, command);
    }

    private static void executePrintTransactions(final ArrayList<User> users,
                                                 final ArrayNode output,
                                                 final CommandInput command) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode transactions = mapper.createObjectNode();

        for (User user : users) {
            if (user.getEmail().equals(command.getEmail())) {
                transactions.put("command", command.getCommand());
                transactions.put("output", user.getTransactions().deepCopy());
                transactions.put("timestamp", command.getTimestamp());
                output.add(transactions);
                break;
            }
        }
    }

    private static void executeAddAccount(final ArrayList<User> users,
                                          final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Account newAccount = AccountFactory.createAccount(
                    command.getAccountType(), command.getCurrency(),
                    command.getTimestamp(), command.getInterestRate());
            if (newAccount.getClass().equals(BusinessAccount.class)) {
                BankingInfo.getBussinessAccounts().put(newAccount.getIban(), newAccount);
                newAccount.setOwner(user);
            }
            user.addAccount(newAccount);
            ObjectNode transactionMapper = new ObjectMapper().createObjectNode();
            transactionMapper.put("description", "New account created");
            transactionMapper.put("timestamp", command.getTimestamp());
            user.getTransactions().add(transactionMapper);
            user.getAccounts().getLast().getAccountTransaction().add(transactionMapper);
        }
    }

    private static void executeDeleteAccount(final ArrayList<User> users,
                                             final CommandInput command,
                                             final ArrayNode output) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            DeleteCommands.deleteAccountByIBAN(user, command.getAccount(),
                    output, command.getTimestamp());
        }
    }

    private static void executePayOnline(final ArrayList<User> users,
                                         final HashMap<String, Commerciant> commerciants,
                                         final CommandInput command,
                                         final ArrayNode output,
                                         final ExchangeRate exchangeRates) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        Commerciant commerciant = commerciants.get(command.getCommerciant());
        for (String key : BankingInfo.getBussinessAccounts().keySet()) {
            Account account = BankingInfo.getBussinessAccounts().get(key);
            for (Card card : account.getCards()) {
                if (card.getCardNumber().equals(command.getCardNumber())) {
                    //cardul apartine unui cont de tip business
                    if (VerifyExistance.emailExistInBankingAccount(command.getEmail(), account)) {
                        Pay.businessPayOnline(card, account, command);
                        return;
                    }
                }
            }
        }
        if (user != null && command.getAmount() > 0) {
            Pay.payOnline(user, commerciant, command, output, exchangeRates);
        }

    }


    /**
     * Generates a report for a specific account based on the provided command inputs,
     * including account validation,
     * transaction filtering by timestamps, and reporting on account details and transactions.
     *
     * @param users   The list of users to search for the user owning the specified account.
     * @param command The command containing the necessary information to generate the report
     *                (account IBAN, start and end timestamps).
     * @return An ObjectNode containing the result of the report generation. If the account
     * or user is not found, an error message is included in the response.
     * If the account is valid, the report includes account details (IBAN, balance, currency)
     * and filtered transactions.
     */
    private static ObjectNode executeReport(final ArrayList<User> users,
                                            final CommandInput command) {
        User user = FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
        ObjectNode report = new ObjectMapper().createObjectNode();

        if (user == null) {
            report.put("command", command.getCommand());
            ObjectNode outputStatus = new ObjectMapper().createObjectNode();
            outputStatus.put("description", "Account not found");
            outputStatus.put("timestamp", command.getTimestamp());
            report.put("output", outputStatus);
            report.put("timestamp", command.getTimestamp());
            return report;
        }

        Account account =
                FindCommands.findAccountByIbanAndAccounts(command.getAccount(),
                        user.getAccounts());
        if (account == null) {
            report.put("command", command.getCommand());
            ObjectNode outputStatus = new ObjectMapper().createObjectNode();
            outputStatus.put("description", "Account not found");
            outputStatus.put("timestamp", command.getTimestamp());
            report.put("output", outputStatus);
            report.put("timestamp", command.getTimestamp());
            return report;
        }

        report.put("command", "report");
        ObjectNode outputReport = new ObjectMapper().createObjectNode();
        outputReport.put("IBAN", command.getAccount());
        outputReport.put("balance", account.getBalance());
        outputReport.put("currency", account.getCurrency());
        ArrayNode reportOut = Report.report(account.getAccountTransaction(),
                command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("transactions", reportOut);
        report.put("output", outputReport);
        report.put("timestamp", command.getTimestamp());

        return report;
    }


    /**
     * Generates a spending report for a specific account based on the provided command inputs,
     * including account validation, transaction filtering by timestamps,
     * and reporting on spendings.
     *
     * @param command The command containing the necessary information to generate the report
     *                (account IBAN, start and end timestamps).
     * @param users   The list of users to search for the user owning the specified account.
     * @return An ObjectNode containing the result of the report generation. If the account or
     * user is not found, an error message is included in the response.
     */
    private static ObjectNode executeSpendingsReport(final CommandInput command,
                                                     final ArrayList<User> users) {
        User user = FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
        ObjectNode report = new ObjectMapper().createObjectNode();
        if (user == null) {
            report.put("command", command.getCommand());
            ObjectNode outputStatus = new ObjectMapper().createObjectNode();
            outputStatus.put("description", "Account not found");
            outputStatus.put("timestamp", command.getTimestamp());
            report.put("output", outputStatus);
            report.put("timestamp", command.getTimestamp());
            return report;
        }
        Account account = FindCommands.findAccountByIbanAndAccounts(command.getAccount(),
                user.getAccounts());
        if (account == null) {
            report.put("command", command.getCommand());
            ObjectNode outputStatus = new ObjectMapper().createObjectNode();
            outputStatus.put("description", "Account not found");
            outputStatus.put("timestamp", command.getTimestamp());
            report.put("output", outputStatus);
            report.put("timestamp", command.getTimestamp());
            return report;
        }
        report.put("command", "spendingsReport");
        ObjectNode outputReport = new ObjectMapper().createObjectNode();
        if (account.getType().equals("savings")) {
            outputReport.put("error", "This kind of report is not supported for a saving account");
            report.put("output", outputReport);
            report.put("timestamp", command.getTimestamp());
            return report;
        }
        outputReport.put("IBAN", command.getAccount());
        outputReport.put("balance", account.getBalance());
        outputReport.put("currency", account.getCurrency());
        ArrayNode transactionsOut =
                Report.spendingReportTransactions(account.getAccountTransaction(),
                        command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("transactions", transactionsOut);
        ArrayNode commerciantsOut =
                Report.spendingReportCommerciants(account.getAccountTransaction(),
                        command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("commerciants",
                SortCommands.sortCommerciants(commerciantsOut));
        report.put("output", outputReport);
        report.put("timestamp", command.getTimestamp());

        return report;
    }

    /**
     * Executes a cash withdrawal for a user from a specific account, checking user existence,
     * card validity, and sufficient balance before processing the transaction.
     *
     * @param command The command containing the necessary information for the withdrawal
     *                (email, card number, amount, etc.).
     * @param users   The list of users to search for the user making the withdrawal.
     * @param output  The output node to which the result of the operation will be added.
     */
    private static void executeWithdrawSavings(final CommandInput command,
                                               final ArrayList<User> users,
                                               final ArrayNode output,
                                               final ExchangeRate exchangeRate) {
        final int minAge = 21;
        User user = FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
        Account account = FindCommands.findAccountByIbanAndAccounts(command.getAccount(),
                user.getAccounts());
        Account beneficiaryAccount = FindCommands.findFirstClasicAccountByCurrency(command.getCurrency(),
                user.getAccounts());
        Double amount = command.getAmount();
        if (!account.getType().equals("savings")) {
            ObjectNode descrption = new ObjectMapper().createObjectNode();
            descrption.put("description", "This account is not of savings type");
            descrption.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descrption);
            account.getAccountTransaction().add(descrption);
            return;
        }

        if (CheckStatus.checkClasicAccountExistance(user.getAccounts()) == null) {
            ObjectNode descrption = new ObjectMapper().createObjectNode();
            descrption.put("description", "You do not have a classic account.");
            descrption.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descrption);
            account.getAccountTransaction().add(descrption);
            return;
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate birthdate = LocalDate.parse(user.getBirthDate(), formatter);
        LocalDate today = LocalDate.now();
        Period age = Period.between(birthdate, today);
        if (age.getYears() >= minAge) {
            //trebuie sa acut primul cont care are currency-ul dat ca parametru in comanda
            Transfer.transferBetweenAccounts(user, account,
                    beneficiaryAccount, amount, exchangeRate);
            ObjectNode descriptionNode = new ObjectMapper().createObjectNode();
            descriptionNode.put("amount", amount);
            descriptionNode.put("classicAccountIBAN", beneficiaryAccount.getIban());
            descriptionNode.put("savingsAccountIBAN", account.getIban());
            descriptionNode.put("description", "Savings withdrawal");
            descriptionNode.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descriptionNode);
            account.getAccountTransaction().add(descriptionNode);
            user.getTransactions().add(descriptionNode);
            beneficiaryAccount.getAccountTransaction().add(descriptionNode);
        } else {
            ObjectNode descrption = new ObjectMapper().createObjectNode();
            descrption.put("description", "You don't have the minimum age required.");
            descrption.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descrption);
            account.getAccountTransaction().add(descrption);
            System.out.println("Persoana nu are varsta necesara");
        }

    }

    private static void executeCashWithdraw(final CommandInput command,
                                            final ArrayList<User> users, final ArrayNode output,
                                            final ExchangeRate exchangeRates) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user == null) {
            ObjectNode description = new ObjectMapper().createObjectNode();
            description.put("command", "cashWithdrawal");
            ObjectNode outputNode = new ObjectMapper().createObjectNode();
            outputNode.put("description", "User not found");
            outputNode.put("timestamp", command.getTimestamp());
            description.put("output", outputNode);
            description.put("timestamp", command.getTimestamp());
            output.add(description);
            return;
        }
        Account account =
                FindCommands.findAccountByCardNumber(command.getCardNumber(), user.getAccounts());
        if (account == null) {
            ObjectNode descrption = new ObjectMapper().createObjectNode();
            descrption.put("command", "cashWithdrawal");
            ObjectNode outputNode = new ObjectMapper().createObjectNode();
            outputNode.put("description", "Card not found");
            outputNode.put("timestamp", command.getTimestamp());
            descrption.put("output", outputNode);
            descrption.put("timestamp", command.getTimestamp());
            output.add(descrption);
            return;
        }
        //problema poate fi de la faptul ca eu nu compar cu ron in cazul conturilor silver
        //trebuie sa dau ca input pentru commision ron si dupa sa convertesc rezultatul primit
        //in valuta contului curent
        double rate = exchangeRates.findExchangeRate("RON", account.getCurrency());
        double convert = command.getAmount() * rate;
        ObjectNode descrption = new ObjectMapper().createObjectNode();
        if (account.getBalance() >= convert) {
            Plan currentPlan = ServicePlanFactory.createPlan(user.getCurrentPlanType());
            assert currentPlan != null;
            double commisionRate = currentPlan.getCommision(command.getAmount());
            double commision = convert * commisionRate;
            account.removeFunds(convert + commision);

            descrption.put("amount", command.getAmount());
            descrption.put("description", "Cash withdrawal of " + command.getAmount());
            descrption.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descrption);
            account.getAccountTransaction().add(descrption);
        } else {
            descrption.put("description", "Insufficient funds");
            descrption.put("timestamp", command.getTimestamp());
            user.getTransactions().add(descrption);
            account.getAccountTransaction().add(descrption);
        }
    }

}
