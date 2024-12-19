package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.fileio.ObjectInput;
import org.poo.find.FindCommands;
import org.poo.paysystem.Pay;
import org.poo.report.Report;

import java.util.ArrayList;

public final class ExecuteCommands {
<<<<<<< HEAD
=======

>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
    private ExecuteCommands() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Processes a series of commands on users and accounts, adding results to the output.
     *
     * @param inputData Input data containing users, exchange rates, and commands.
<<<<<<< HEAD
     * @param output Collection where the results of command execution are added.
=======
     * @param output    Collection where the results of command execution are added.
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
     */
    public static void execute(final ObjectInput inputData, final ArrayNode output) {
        ArrayList<User> users = getUsersFromInput(inputData);
        ExchangeRate exchangeRates = new ExchangeRate(inputData.getExchangeRates());
        CommandInput[] commands = inputData.getCommands();

        for (CommandInput command : commands) {
<<<<<<< HEAD
            if (command.getTimestamp() == 375) {
                System.out.println("stop");
            }

            System.out.println(command.getTimestamp() + "\n");
            switch (command.getCommand()) {
                case "printUsers":
                    handlePrintUsers(users, output, command);
                    break;
                case "printTransactions":
                    handlePrintTransactions(users, output, command);
                    break;
                case "addAccount":
                    handleAddAccount(users, command);
                    break;
                case "createCard":
                    CreateCommands.createCard(command, users);
                    break;
                case "addFunds":
                    AddCommands.funds(command, users);
                    break;
                case "deleteAccount":
                    handleDeleteAccount(users, command, output);
                    break;
                case "createOneTimeCard":
                    CreateCommands.createOneTimeCard(command, users);
                    break;
                case "deleteCard":
                    handleDeleteCard(users, command);
                    break;
                case "payOnline":
                    handlePayOnline(users, command, output, exchangeRates);
                    break;
                case "sendMoney":
                    SendMoney.sendMoney(users, command, exchangeRates);
                    break;
                case "setAlias":
                    handleSetAlias(users, command);
                    break;
                case "checkCardStatus":
                    handleCheckCardStatus(users, command, output);
                    break;
                case "setMinimumBalance":
                    handleSetMinimumBalance(users, command);
                    break;
                case "splitPayment":
                    SendMoney.spiltPayment(users, command, exchangeRates);
                    break;
                case "report":
                    output.add(executeReport(command, users));
                    break;
                case "spendingsReport":
                    output.add(executeSpendingsReport(command, users));
                    break;
                case "changeInterestRate":
                    handleChangeInterestRate(command, users, output);
                    break;
                case "addInterest":
                    output.add(InterestCommands.addInterest(command, users));
                    break;
                default:
                    break;
=======
            System.out.println(command.getTimestamp() + "\n");

            // Route command to its specific handler method
            switch (command.getCommand()) {
                case "printUsers" -> executePrintUsers(users, output, command);
                case "printTransactions" -> executePrintTransactions(users, output, command);
                case "createCard" -> CreateCommands.createCard(command, users);
                case "addFunds" -> AddCommands.funds(command, users);
                case "addAccount" -> executeAddAccount(users, command);
                case "deleteAccount" -> executeDeleteAccount(users, command, output);
                case "createOneTimeCard" -> CreateCommands.createOneTimeCard(command, users);
                case "deleteCard" -> handleDeleteCard(users, command);
                case "payOnline" -> executePayOnline(users, command, output, exchangeRates);
                case "sendMoney" -> SendMoney.sendMoney(users, command, exchangeRates);
                case "setAlias" -> handleSetAlias(users, command);
                case "checkCardStatus" -> handleCheckCardStatus(users, command, output);
                case "setMinimumBalance" -> handleSetMinimumBalance(users, command);
                case "splitPayment" -> SendMoney.spiltPayment(users, command, exchangeRates);
                case "report" -> output.add(executeReport(users, command));
                case "spendingsReport" -> output.add(executeSpendingsReport(command, users));
                case "changeInterestRate" -> handleChangeInterestRate(command, users, output);
                case "addInterest" -> output.add(InterestCommands.addInterest(command, users));
                default -> System.out.println("Unknown command: " + command.getCommand());
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
            }
        }
    }

<<<<<<< HEAD
    private static void handlePrintUsers(final ArrayList<User> users,
                                final ArrayNode output, final CommandInput command) {
        DebugCommands.printUsers(users, output, command);
    }

    private static void handlePrintTransactions(final ArrayList<User> users,
                                final ArrayNode output, final CommandInput command) {
=======
    private static ArrayList<User> getUsersFromInput(final ObjectInput inputData) {
        ArrayList<User> users = new ArrayList<>();
        for (var userInput : inputData.getUsers()) {
            users.add(new User(userInput));
        }
        return users;
    }

    // ========================= HANDLERS FOR EACH COMMAND =========================
    private static void handleChangeInterestRate(final CommandInput command,
                        final ArrayList<User> users, final ArrayNode output) {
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
                FindCommands.findAccountByIBANAndUser(command.getAccount(),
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
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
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

<<<<<<< HEAD
    private static void handleAddAccount(final ArrayList<User> users,
                                         final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Account newAccount =
            new Account(command.getCurrency(), command.getAccountType(),
                                                command.getTimestamp());
=======
    private static void executeAddAccount(final ArrayList<User> users,
                                          final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Account newAccount =
                    new Account(command.getCurrency(),
                            command.getAccountType(), command.getTimestamp());
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
            user.addAccount(newAccount);

            ObjectNode transactionMapper = new ObjectMapper().createObjectNode();
            transactionMapper.put("description", "New account created");
            transactionMapper.put("timestamp", command.getTimestamp());
            user.getTransactions().add(transactionMapper);
            user.getAccounts().getLast().getAccountTransaction().add(transactionMapper);
        }
    }

<<<<<<< HEAD
    private static void handleDeleteAccount(final ArrayList<User> users,
                        final CommandInput command, final ArrayNode output) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        DeleteCommands.deleteAccountByIBAN(user, command.getAccount(),
                    output, command.getTimestamp());
    }

    private static void handleDeleteCard(final ArrayList<User> users,
                                         final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        DeleteCommands.deleteCardByCardNumber(user,
                command.getCardNumber(), command.getTimestamp());
    }

    private static void handlePayOnline(final ArrayList<User> users,
                            final CommandInput command, final ArrayNode output,
                                        final ExchangeRate exchangeRates) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        Pay.payOnline(user, command, output, exchangeRates);
    }

    private static void handleSetAlias(final ArrayList<User> users,
                                       final CommandInput command) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        Account account =
            FindCommands.findAccountByIBANAndUser(command.getAccount(),
                    user.getAccounts());
        assert account != null;
        account.setAlias(command.getAlias());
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

    private static void handleSetMinimumBalance(final ArrayList<User> users,
                                                final CommandInput command) {
        Account account =
                FindCommands.findAccountByAccountNumber(command.getAccount(), users);
        assert account != null;
        account.setMinBalance(command.getAmount());
    }

    private static void handleChangeInterestRate(final CommandInput command,
                                final ArrayList<User> users, final ArrayNode output) {
        ObjectNode changeInterestRateOutput =
                InterestCommands.changeInterestRate(command, users);
        if (changeInterestRateOutput != null) {
            output.add(changeInterestRateOutput);
        }
    }

    private static ObjectNode executeReport(final CommandInput command,
                                            final ArrayList<User> users) {
=======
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
                                         final CommandInput command,
                                         final ArrayNode output,
                                         final ExchangeRate exchangeRates) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Pay.payOnline(user, command, output, exchangeRates);
        }
    }

    private static ObjectNode executeReport(final ArrayList<User> users,
                                            final CommandInput command) {
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
        User user = FindCommands.findUserByIBANAndUsers(command.getAccount(), users);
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

<<<<<<< HEAD
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(),
                user.getAccounts());
=======
        Account account =
                FindCommands.findAccountByIBANAndUser(command.getAccount(),
                        user.getAccounts());
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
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

    private static ObjectNode executeSpendingsReport(final CommandInput command,
                                                     final ArrayList<User> users) {
        User user = FindCommands.findUserByIBANAndUsers(command.getAccount(), users);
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
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(),
<<<<<<< HEAD
                            user.getAccounts());
=======
                user.getAccounts());
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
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
<<<<<<< HEAD
                    Report.spendingReportCommerciants(account.getAccountTransaction(),
                    command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("commerciants",
                        SortCommands.sortCommerciants(commerciantsOut));
=======
                Report.spendingReportCommerciants(account.getAccountTransaction(),
                        command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("commerciants",
                SortCommands.sortCommerciants(commerciantsOut));
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
        report.put("output", outputReport);
        report.put("timestamp", command.getTimestamp());

        return report;
    }
<<<<<<< HEAD

    private static ArrayList<User> getUsersFromInput(final ObjectInput input) {
        ArrayList<User> users = new ArrayList<>();
        for (org.poo.fileio.UserInput userInput : input.getUsers()) {
            users.add(new User(userInput));
        }
        return users;
    }
=======
>>>>>>> 6899407 (Nu merg testele 19 si 20, probleme la balance)
}
