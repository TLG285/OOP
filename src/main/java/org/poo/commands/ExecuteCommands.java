package org.poo.commands;

import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.entities.ExchangeRate;
import org.poo.entities.User;
import org.poo.fileio.*;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class ExecuteCommands {
    public static void execute(ObjectInput inputData, ArrayNode output) {
        //luam user input-ul si il salvam in noile clase creeate
        ArrayList<User> users = ExecuteCommands.getUsersFromInput(inputData);
        //luam exchange input-ul si il salvam in noile clase creeate
        ArrayList<ExchangeRate> exchangeRates = ExecuteCommands.getExchangeRatesFromInput(inputData);
        //commands stocheaza comenzile care trebuie realizate in executia programului
        CommandInput[] commands = inputData.getCommands();
        //aici se afla input-ul comerciantului
        CommerciantInput[] commerciants = inputData.getCommerciants();
        for (int i = 0; i < commands.length; i++) {
            if (commands[i].getTimestamp() == 7) {
                System.out.println("stop");
            }
            switch (commands[i].getCommand()) {
                case "printUsers":
                    DebugCommands.printUsers(users, output, commands[i]);
                    break;
                case "printTransactions":
                    //iteram prin useri sa-l gasim pe cel cu adresa de email corespunzatoare
                    for (User user : users) {
                        if (user.getEmail().equals(commands[i].getEmail())) {
                            DebugCommands.printTransactions(user, output);
                        }
                    }
                    break;
                case "addAccount":
                    User user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    if (user != null) {
                        Account newAccount = new Account(commands[i].getCurrency(), commands[i].getAccountType(), commands[i].getTimestamp());
                        user.addAccount(newAccount);
                    }
                    break;
                case "createCard":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    Account account = FindCommands.findAccountByIBAN(commands[i].getAccount(), user.getAccounts());
                    Card newCard = new Card();
                    account.addCard(newCard);
                    break;
                case "addFunds":
                    for (int j = 0; j < users.size(); j++) {
                        account = FindCommands.findAccountByIBAN(commands[i].getAccount(), users.get(j).getAccounts());
                        if (account != null) {
                            account.addFunds(commands[i].getAmount());
                        }
                    }
                    break;
                case "deleteAccount":
                    user = FindCommands.findUserByEmail(commands[i].getEmail(), users);
                    DeleteCommands.deleteAccountByIBAN(user, commands[i].getAccount(), output, commands[i].getTimestamp());
                    break;
                default:
                    break;

            }
        }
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

    public static ArrayList<ExchangeRate> getExchangeRatesFromInput(ObjectInput input) {
        ExchangeInput[] exchangeRatesInputs = input.getExchangeRates();
        ArrayList<ExchangeRate> exchangeRates = new ArrayList<ExchangeRate>();
        for (ExchangeInput exchangeRatesInput : exchangeRatesInputs) {
            ExchangeRate exchangeRate = new ExchangeRate(exchangeRatesInput);
            exchangeRates.add(exchangeRate);
        }
        return exchangeRates;
    }
}
