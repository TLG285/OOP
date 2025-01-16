package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public final class InterestCommands {
    private InterestCommands() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Changes the interest rate of a savings account.
     * If the account is not a savings account, an error message is returned.
     *
     * @param command the command containing account and interest rate information
     * @param users   the list of users to find the account
     * @return a report containing the result of the operation or null
     */

    public static ObjectNode changeInterestRate(final CommandInput command,
                                                final ArrayList<User> users) {
        User user =
                FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
        Account account =
                FindCommands.findAccountByIbanAndAccounts(command.getAccount(), user.getAccounts());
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
        account.setInterestRate(command.getInterestRate());
        ObjectNode interestOutput = new ObjectMapper().createObjectNode();
        interestOutput.put("description",
                CreateCommands.createStringInterestChange(command.getInterestRate()));
        interestOutput.put("timestamp", command.getTimestamp());
        user.getTransactions().add(interestOutput);
        account.getAccountTransaction().add(interestOutput);
        return null;
    }

    /**
     * Adds interest to the balance of a savings account based on its interest rate.
     * If the account is not a savings account, an error message is returned.
     *
     * @param command the command containing account and interest rate information
     * @param users   the list of users to find the account
     * @return a report containing the result of the operation
     */

    public static void addInterest(final CommandInput command, final ArrayList<User> users,
                                   final ArrayNode output) {
        User user =
                FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
        Account account =
                FindCommands.findAccountByIbanAndAccounts(command.getAccount(), user.getAccounts());
        ObjectNode report = new ObjectMapper().createObjectNode();
        if (account == null) {
            System.out.println("nu exista cont pt interestRate");
            return;
        }

        if (!account.getType().equals("savings")) {
            report.put("command", command.getCommand());
            ObjectNode out = new ObjectMapper().createObjectNode();
            out.put("description", "This is not a savings account");
            out.put("timestamp", command.getTimestamp());
            report.put("output", out);
            report.put("timestamp", command.getTimestamp());
            output.add(out);
        }
        Double interestIncome = account.getBalance() * account.getInterestRate();
        account.addFunds(interestIncome);
        ObjectNode out = new ObjectMapper().createObjectNode();
        out.put("amount", interestIncome);
        out.put("currency", account.getCurrency());
        out.put("description", "Interest rate income");
        out.put("timestamp", command.getTimestamp());
        user.getTransactions().add(out);
        account.getAccountTransaction().add(out);
        System.out.println("cont de tip savings");

    }
}
