package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class InterestCommands {
    public static ObjectNode changeInterestRate(CommandInput command, ArrayList<User> users) {
        User user = FindCommands.findUserByIBANAndUsers(command.getAccount(), users);
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
        ObjectNode report = new ObjectMapper().createObjectNode();
        if (account == null) {
            return null;
        }
        if (!account.getType().equals("savings")) {
            report.put("command", command.getCommand());
            ObjectNode output = new ObjectMapper().createObjectNode();
            output.put("description", "This is not a savings account");
            output.put("timestamp", command.getTimestamp());
            report.put("output", output);
            report.put("timestamp", command.getTimestamp());
            return report;
        }
        System.out.println("se poate schimba interest rate");
        account.setInterestRate(command.getInterestRate());
        ObjectNode interestOutput = new ObjectMapper().createObjectNode();
        interestOutput.put("description", CreateCommands.createStringInterestChange(command.getInterestRate()));
        interestOutput.put("timestamp", command.getTimestamp());
        user.getTransactions().add(interestOutput);
        account.getAccountTransaction().add(interestOutput);
        return null;
    }

    public static ObjectNode addInterest(CommandInput command, ArrayList<User> users) {
        User user = FindCommands.findUserByIBANAndUsers(command.getAccount(), users);
        Account account = FindCommands.findAccountByIBANAndUser(command.getAccount(), user.getAccounts());
        ObjectNode report = new ObjectMapper().createObjectNode();
        if (account == null) {
            System.out.println("nu exista cont pt interestRate");
        }
        if (!account.getType().equals("savings")) {
            report.put("command", command.getCommand());
            ObjectNode output = new ObjectMapper().createObjectNode();
            output.put("description", "This is not a savings account");
            output.put("timestamp", command.getTimestamp());
            report.put("output", output);
            report.put("timestamp", command.getTimestamp());
            return report;
        }
        System.out.println("se poate schimba interestRate");
        account.setBalance(account.getBalance() * (1 + account.getInterestRate()));
        return report;
    }
}
