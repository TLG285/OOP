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

    public static void changeSpendingLimit(CommandInput input, ArrayNode output) {
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        if (account == null) {
            System.out.println("nu se poate atribui spendingLimit, contul nu exista");
            return;
        }
        User owner = account.getOwner();
        if (owner == null) {
            System.out.println("nu se poate atribui spendingLimit, owner-ul nu exista");
            return;
        }
        if (owner.getEmail().equals(input.getEmail())) {
            account.setSpendingLimit(input.getAmount());
        } else {
            ObjectNode spendingNode = new ObjectMapper().createObjectNode();
            spendingNode.put("command", input.getCommand());
            ObjectNode outputNode = new ObjectMapper().createObjectNode();
            outputNode.put("timestamp", input.getTimestamp());
            outputNode.put("description", "You must be owner in order to change spending limit.");
            spendingNode.put("output", outputNode);
            spendingNode.put("timestamp", input.getTimestamp());
            output.add(spendingNode);

        }
    }

    public static void changeDepositLimit(CommandInput input) {
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        account.setDepositLimit(input.getAmount());
    }

    public static void businessReport(CommandInput input, ArrayNode output) {
        switch (input.getType()) {
            case "transaction":
                businessReportTransaction(input, output);
                break;
            case "commerciant":
                businessReportCommerciant(input, output);
                break;
            default:
                System.out.println("nu exista acest tip de tranzactie");
                break;
        }
    }

    public static void businessReportTransaction(CommandInput input, ArrayNode output) {
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        ObjectNode businessReportNode = new ObjectMapper().createObjectNode();
        businessReportNode.put("command", input.getCommand());
        ObjectNode outputNode = new ObjectMapper().createObjectNode();
        outputNode.put("IBAN", account.getIban());
        outputNode.put("balance", account.getBalance());
        outputNode.put("currency", account.getCurrency());
        outputNode.put("spending limit", account.getSpendingLimit());
        outputNode.put("deposit limit", account.getDepositLimit());
        outputNode.put("statistics type", "transaction");
        ArrayNode managersArray = new ObjectMapper().createArrayNode();
        double totalSpent = 0.0;
        double totalDeposit = 0.0;
        for (User user : account.getManagers()) {
            ObjectNode managerNode = new ObjectMapper().createObjectNode();
            managerNode.put("username", user.getLastName() + " " + user.getFirstName());
            managerNode.put("spent", account.getAccountSpending(user.getEmail()));
            totalSpent += account.getAccountSpending(user.getEmail());
            managerNode.put("deposited", account.getAccountDeposit(user.getEmail()));
            totalDeposit += account.getAccountDeposit(user.getEmail());
            managersArray.add(managerNode);
        }
        outputNode.put("managers", managersArray);
        ArrayNode employeesArray = new ObjectMapper().createArrayNode();
        for (User user : account.getEmployees()) {
            ObjectNode managerNode = new ObjectMapper().createObjectNode();
            managerNode.put("username", user.getLastName() + " " + user.getFirstName());
            totalSpent += account.getAccountSpending(user.getEmail());
            managerNode.put("spent", account.getAccountSpending(user.getEmail()));
            managerNode.put("deposited", account.getAccountDeposit(user.getEmail()));
            totalDeposit += account.getAccountDeposit(user.getEmail());
            employeesArray.add(managerNode);
        }
        outputNode.put("employees", employeesArray);
        outputNode.put("total spent", totalSpent);
        outputNode.put("total deposited", totalDeposit);
        businessReportNode.put("output", outputNode);
        businessReportNode.put("command", input.getCommand());
        businessReportNode.put("timestamp", input.getTimestamp());
        output.add(businessReportNode);
    }

    public static void businessReportCommerciant(CommandInput input, ArrayNode output) {
        Account account = BankingInfo.getBussinessAccounts().get(input.getAccount());
        ObjectNode businessReportNode = new ObjectMapper().createObjectNode();
        businessReportNode.put("command", input.getCommand());
        ObjectNode outputNode = new ObjectMapper().createObjectNode();
        outputNode.put("IBAN", account.getIban());
        outputNode.put("balance", account.getBalance());
        outputNode.put("commerciants", account.getCommerciants());
        outputNode.put("currency", account.getCurrency());
        outputNode.put("spending limit", account.getSpendingLimit());
        outputNode.put("deposit limit", account.getDepositLimit());
        outputNode.put("statistics type", "commerciant");
        businessReportNode.put("output", outputNode);
        businessReportNode.put("timestamp", input.getTimestamp());
        output.add(businessReportNode);
    }
}
