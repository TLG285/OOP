package org.poo.businessaccounts;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

public class BusinessCommands {
    public static void addNewBusinessAssociate(CommandInput input) {
        User user = FindCommands.findUserByIBANAndUsers(input.getAccount(), BankingInfo.getUsers());
        if (user == null) {
            System.out.println("nu exista user-ul cautat pentru acest cont");
            return;
        }
        User addedUser = FindCommands.findUserByEmail(input.getEmail(), BankingInfo.getUsers());
        Account baccount = BankingInfo.getBussinessAccounts().get(input.getAccount());
        baccount.addUser(addedUser, input.getRole());

    }

    public static void changeSpendingLimit(CommandInput input) {
        User user = FindCommands.findUserByIBANAndUsers(input.getAccount(), BankingInfo.getUsers());
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        account.setSpendingLimit(input.getSpendingLimit());
    }

    public static void changeDepositLimit(CommandInput input) {
        User user = FindCommands.findUserByIBANAndUsers(input.getAccount(), BankingInfo.getUsers());
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        account.setDepositLimit(input.getDepositLimit());
    }

    public static void businessReport(CommandInput input, ArrayNode output) {
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        ObjectNode businessReportNode = new ObjectMapper().createObjectNode();
        businessReportNode.put("command", input.getCommand());
        ObjectNode outputNode = new ObjectMapper().createObjectNode();
        outputNode.put("IBAN", account.getIban());
        outputNode.put("balance", account.getBalance());
        outputNode.put("currency", account.getCurrency());
        outputNode.put("spending limit", account.getSpendingLimit());
        outputNode.put("deposit_limit", account.getDepositLimit());
        outputNode.put("statistics type", "transaction");
        ArrayNode managersArray = new ObjectMapper().createArrayNode();
        for (User user : account.getManagers()) {
            ObjectNode managerNode = new ObjectMapper().createObjectNode();
            managerNode.put("username", user.getLastName() + " " + user.getFirstName());
            managerNode.put("spent", "nu am implementat inca");
            managerNode.put("deposited", "nu am implementat inca");
            managersArray.add(managerNode);
        }
        outputNode.put("managers", managersArray);
        ArrayNode employeesArray = new ObjectMapper().createArrayNode();
        for (User user : account.getEmployees()) {
            ObjectNode managerNode = new ObjectMapper().createObjectNode();
            managerNode.put("username", user.getLastName() + " " + user.getFirstName());
            managerNode.put("spent", "nu am implementat inca");
            managerNode.put("deposited", "nu am implementat inca");
            employeesArray.add(managerNode);
        }
        outputNode.put("employees", employeesArray);
        outputNode.put("total spent", "idk");
        outputNode.put("total deposited", "idk");
        businessReportNode.put("output", outputNode);
        businessReportNode.put("command", input.getCommand());
        businessReportNode.put("timestamp", input.getTimestamp());
        output.add(businessReportNode);
    }
}
