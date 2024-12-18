package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
import org.poo.entities.User;
import org.poo.fileio.*;
import org.poo.find.FindCommands;
import org.poo.paysystem.Pay;
import org.poo.report.Report;

import java.sql.Array;
import java.util.ArrayList;

public class ExecuteCommands {
    public static void execute(ObjectInput inputData, ArrayNode output) {
        //luam user input-ul si il salvam in noile clase creeate
        ArrayList<User> users = ExecuteCommands.getUsersFromInput(inputData);
        //luam exchange input-ul si il salvam in graful de costuri
        ExchangeRate exchangeRates = new ExchangeRate(inputData.getExchangeRates());

        CommandInput[] commands = inputData.getCommands();
        //aici se afla input-ul comerciantului
        CommerciantInput[] commerciants = inputData.getCommerciants();
        for (int i = 0; i < commands.length; i++) {
            if (commands[i].getTimestamp() == 38) {
                System.out.println("stop");
            }
            switch (commands[i].getCommand()) {
                case "printUsers":
                    DebugCommands.printUsers(users, output, commands[i]);
                    break;
                case "printTransactions":
                    //iteram prin useri sa-l gasim pe cel cu adresa de email corespunzatoare
                    ObjectMapper mapper = new ObjectMapper();
                    ObjectNode transactions = mapper.createObjectNode();
                    for (User user : users) {
                        if (user.getEmail().equals(commands[i].getEmail())) {
                            transactions.put("command", commands[i].getCommand());
                            transactions.put("output", user.getTransactions().deepCopy());
                            transactions.put("timestamp", commands[i].getTimestamp());
                            output.add(transactions);
                            break;
                        }
                    }

                    break;
                case "addAccount":

                    User user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    if (user != null) {
                        Account newAccount = new Account(commands[i].getCurrency(), commands[i].getAccountType(), commands[i].getTimestamp());
                        user.addAccount(newAccount);
                    }
                    ObjectNode transactionMapper = new ObjectMapper().createObjectNode();
                    transactionMapper.put("description", "New account created");
                    transactionMapper.put("timestamp", commands[i].getTimestamp());
                    user.getTransactions().add(transactionMapper);
                    break;
                case "createCard":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    Account account = FindCommands.findAccountByIBANAndUser(commands[i].getAccount(), user.getAccounts());
                    Card newCard = new Card();
                    account.addCard(newCard);
                    SetCommands.setCardStatus(newCard, "active");
                    ObjectNode cardDetails = new ObjectMapper().createObjectNode();
                    cardDetails.put("timestamp", commands[i].getTimestamp());
                    cardDetails.put("description", "New card created");
                    cardDetails.put("card", account.getCards().getLast().getCardNumber());
                    cardDetails.put("cardHolder", commands[i].getEmail());
                    cardDetails.put("account", commands[i].getAccount());
                    user.getTransactions().add(cardDetails);
                    break;
                case "addFunds":
                    for (int j = 0; j < users.size(); j++) {
                        account = FindCommands.findAccountByIBANAndUser(commands[i].getAccount(), users.get(j).getAccounts());
                        if (account != null) {
                            account.addFunds(commands[i].getAmount());
                        }
                    }
                    break;
                case "deleteAccount":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    DeleteCommands.deleteAccountByIBAN(user, commands[i].getAccount(), output, commands[i].getTimestamp());
                    break;
                case "createOneTimeCard":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    account = FindCommands.findAccountByIBANAndUser(commands[i].getAccount(), user.getAccounts());
                    OneTimeCard newOneTimeCard = new OneTimeCard();
                    assert account != null;
                    account.addOneTimeCard(newOneTimeCard);
                    SetCommands.setCardStatus(newOneTimeCard, "active");
                    cardDetails = new ObjectMapper().createObjectNode();
                    cardDetails.put("timestamp", commands[i].getTimestamp());
                    cardDetails.put("description", "New card created");
                    cardDetails.put("card", account.getCards().getLast().getCardNumber());
                    cardDetails.put("cardHolder", commands[i].getEmail());
                    cardDetails.put("account", commands[i].getAccount());
                    user.getTransactions().add(cardDetails);
                    break;
                case "deleteCard":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    assert user != null;
                    DeleteCommands.deleteCardByCardNumber(user, commands[i].getCardNumber(), commands[i].getTimestamp());
                    break;
                case "payOnline":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    assert user != null;
                    Pay.payOnline(user, commands[i], output, exchangeRates);

                    break;
                case "sendMoney":
                    SendMoney.sendMoney(users, commands[i], exchangeRates);
                    break;
                case "setAlias":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    assert user != null;
                    account = FindCommands.findAccountByIBANAndUser(commands[i].getAccount(), user.getAccounts());
                    account.setAlias(commands[i].getAlias());
                    break;
                case "checkCardStatus":
                    //daca ala de mai jos returneaza null, cardul nu exista
                    if (CheckStatus.checkCardStatus(users, commands[i]) == null) {
                        ObjectNode cardStatus = new ObjectMapper().createObjectNode();
                        cardStatus.put("command", "checkCardStatus");
                        ObjectNode outputStatus = new ObjectMapper().createObjectNode();
                        outputStatus.put("description", "Card not found");
                        outputStatus.put("timestamp", commands[i].getTimestamp());
                        cardStatus.put("output", outputStatus);
                        cardStatus.put("timestamp", commands[i].getTimestamp());
                        output.add(cardStatus);
                    }
                    break;
                case "setMinimumBalance":
                    account = FindCommands.findAccountByAccountNumber(commands[i].getAccount(), users);
                    assert account != null;
                    account.setMinBalance(commands[i].getAmount());
                    break;
                case "splitPayment":
                    SendMoney.spiltPayment(users, commands[i], exchangeRates);
                    break;
                case "report":
                    output.add(executeReport(commands[i], users));
                    break;
                case "spendingsReport":
                    output.add(executeSpendingsReport(commands[i], users));
                    break;
                case "changeInterestRate":
                    output.add(InterestCommands.changeInterestRate(commands[i], users));
                    break;
                case "addInterest":
                    output.add(InterestCommands.addInterest(commands[i], users));
                    break;
                default:
                    break;
            }
        }
    }

    public static ObjectNode executeReport(CommandInput command, ArrayList<User> users) {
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
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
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
        ArrayNode reportOut = Report.report(account.getAccountTransaction(), command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("transactions", reportOut);
        report.put("output", outputReport);
        report.put("timestamp", command.getTimestamp());
        return report;
    }

    public static ObjectNode executeSpendingsReport(CommandInput command, ArrayList<User> users) {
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
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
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
        outputReport.put("IBAN", command.getAccount());
        outputReport.put("balance", account.getBalance());
        outputReport.put("currency", account.getCurrency());
        ArrayNode transactionsOut = new ObjectMapper().createArrayNode();
        transactionsOut = Report.spendingReportTransactions(account.getAccountTransaction(), command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("transactions", transactionsOut);
        ArrayNode commerciantsOut = new ObjectMapper().createArrayNode();
        commerciantsOut = Report.spendingReportCommerciants(account.getAccountTransaction(), command.getStartTimestamp(), command.getEndTimestamp());
        outputReport.put("commerciants", SortCommands.sortCommerciants(commerciantsOut));
        report.put("output", outputReport);
        report.put("timestamp", command.getTimestamp());
        return report;
    }

    public static ArrayList<User> getUsersFromInput(ObjectInput input) {
        UserInput UserInput[] = input.getUsers();
        ArrayList<User> users = new ArrayList<User>();
        for (org.poo.fileio.UserInput userInput : UserInput) {
            User user = new User(userInput);
            users.add(user);
        }
        return users;
    }

}
