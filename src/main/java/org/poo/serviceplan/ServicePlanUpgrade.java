package org.poo.serviceplan;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.commands.ExchangeRate;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class ServicePlanUpgrade {
    static double SILVER_AMOUNT = 100;
    static double SILVER_TO_GOLD_AMOUNT = 250;
    static double GOLD_AMOUNT = 350;

    public static void Upgrade(CommandInput command, ArrayList<User> users, final ArrayNode output, ExchangeRate exchangeRate) {
        User user = FindCommands.findUserByIBANAndUsers(command.getAccount(), users);
        if (user == null) {
            ObjectNode upgradeNode = new ObjectMapper().createObjectNode();
            upgradeNode.put("command", command.getCommand());
            ObjectNode outputNode = new ObjectMapper().createObjectNode();
            outputNode.put("description", "Account not found");
            outputNode.put("timestamp", command.getTimestamp());
            upgradeNode.put("output", outputNode);
            upgradeNode.put("timestamp", command.getTimestamp());
            output.add(upgradeNode);
            return;
        }
        Account account = FindCommands.findAccountByIBANAndAccounts(command.getAccount(), user.getAccounts());
        String newPlan = command.getNewPlanType();
        switch (newPlan) {
            case "silver" -> handleSilverCase(user, account, exchangeRate, command.getTimestamp());
            case "gold" -> handleGoldCase(user, account, exchangeRate, command.getTimestamp());
        }
    }

    public static void handleSilverCase(User user, Account account, ExchangeRate exchangeRate, Integer timestamp) {
        ServicePlanFactory.PlanType currentType = user.getCurrentPlanType();
        double rate = exchangeRate.findExchangeRate("RON", account.getCurrency());
        if (currentType.equals(ServicePlanFactory.PlanType.silver)) {
            System.out.println("planul e deja silver");
        } else if (account.getBalance() < SILVER_AMOUNT * rate) {
            ObjectNode silverUpgrade = new ObjectMapper().createObjectNode();
            silverUpgrade.put("description", "Insufficient funds");
            silverUpgrade.put("timestamp", timestamp);
            user.getTransactions().add(silverUpgrade);
            account.getAccountTransaction().add(silverUpgrade);
            return;
        } else {
            user.setCurrentPlanType(ServicePlanFactory.PlanType.silver);
            account.removeFunds(SILVER_AMOUNT * rate);
            ObjectNode silverUpgrade = new ObjectMapper().createObjectNode();
            silverUpgrade.put("accountIBAN", account.getIban());
            silverUpgrade.put("description", "Upgrade plan");
            silverUpgrade.put("newPlanType", "silver");
            silverUpgrade.put("timestamp", timestamp);
            user.getTransactions().add(silverUpgrade);
            account.getAccountTransaction().add(silverUpgrade);
        }
    }

    public static void handleGoldCase(User user, Account account, ExchangeRate exchangeRate, Integer timestamp) {
        ServicePlanFactory.PlanType currentType = user.getCurrentPlanType();
        double rate = exchangeRate.findExchangeRate("RON", account.getCurrency());
        if (currentType.equals(ServicePlanFactory.PlanType.gold)) {
            System.out.println("planul e deja gold");

        } else if (currentType.equals(ServicePlanFactory.PlanType.silver)) {
            user.setCurrentPlanType(ServicePlanFactory.PlanType.gold);
            account.removeFunds(SILVER_TO_GOLD_AMOUNT * rate);
            ObjectNode goldUpgrade = new ObjectMapper().createObjectNode();
            goldUpgrade.put("accountIBAN", account.getIban());
            goldUpgrade.put("description", "Upgrade plan");
            goldUpgrade.put("newPlanType", "gold");
            goldUpgrade.put("timestamp", timestamp);
            user.getTransactions().add(goldUpgrade);
            account.getAccountTransaction().add(goldUpgrade);
        } else {
            user.setCurrentPlanType(ServicePlanFactory.PlanType.gold);
            account.removeFunds(GOLD_AMOUNT * rate);
            ObjectNode goldUpgrade = new ObjectMapper().createObjectNode();
            goldUpgrade.put("accountIBAN", account.getIban());
            goldUpgrade.put("description", "Upgrade plan");
            goldUpgrade.put("newPlanType", "gold");
            goldUpgrade.put("timestamp", timestamp);
            user.getTransactions().add(goldUpgrade);
            account.getAccountTransaction().add(goldUpgrade);
        }
    }
}
