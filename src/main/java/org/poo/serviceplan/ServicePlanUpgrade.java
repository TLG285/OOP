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

public final class ServicePlanUpgrade {
    private static final double SILVER_AMOUNT = 100;
    private static final double SILVER_TO_GOLD_AMOUNT = 250;
    private static final double GOLD_AMOUNT = 350;

    private ServicePlanUpgrade() {
        throw new UnsupportedOperationException("UtilityClass");

    }

    /**
     * Upgrades the user's plan based on the provided command.
     *
     * @param command      the command containing the details of the upgrade request.
     * @param users        the list of users.
     * @param output       the output array to add the results of the operation.
     * @param exchangeRate the exchange rate service to find currency rates.
     */
    public static void upgrade(final CommandInput command, final ArrayList<User> users,
                               final ArrayNode output, final ExchangeRate exchangeRate) {
        User user = FindCommands.findUserByIbanAndUsers(command.getAccount(), users);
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
        Account account = FindCommands.findAccountByIbanAndAccounts(
                command.getAccount(), user.getAccounts());
        String newPlan = command.getNewPlanType();
        switch (newPlan) {
            case "silver" -> {
                assert account != null;
                handleSilverCase(user, account, exchangeRate, command.getTimestamp());
            }
            case "gold" -> {
                assert account != null;
                handleGoldCase(user, account, exchangeRate, command.getTimestamp());
            }
            default -> System.out.println("Invalid new plan");
        }
    }

    /**
     * Handles the case where the user upgrades to the Silver plan.
     *
     * @param user         the user upgrading their plan.
     * @param account      the user's account to deduct funds from.
     * @param exchangeRate the exchange rate service to find the applicable rates.
     * @param timestamp    the timestamp of the request.
     */
    public static void handleSilverCase(final User user, final Account account,
                                        final ExchangeRate exchangeRate, final Integer timestamp) {
        ServicePlanFactory.PlanType currentType = user.getCurrentPlanType();
        double rate = exchangeRate.findExchangeRate("RON", account.getCurrency());
        if (currentType.equals(ServicePlanFactory.PlanType.silver)) {
            ObjectNode descriptionNode = new ObjectMapper().createObjectNode();
            descriptionNode.put("description", "The user already has the silver plan.");
            descriptionNode.put("timestamp", timestamp);
            user.getTransactions().add(descriptionNode);
            account.getAccountTransaction().add(descriptionNode);
            System.out.println("planul e deja silver");
        } else if (account.getBalance() < SILVER_AMOUNT * rate) {
            ObjectNode silverUpgrade = new ObjectMapper().createObjectNode();
            silverUpgrade.put("description", "Insufficient funds");
            silverUpgrade.put("timestamp", timestamp);
            user.getTransactions().add(silverUpgrade);
            account.getAccountTransaction().add(silverUpgrade);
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

    /**
     * Handles the case where the user upgrades to the Gold plan.
     *
     * @param user         the user upgrading their plan.
     * @param account      the user's account to deduct funds from.
     * @param exchangeRate the exchange rate service to find the applicable rates.
     * @param timestamp    the timestamp of the request.
     */
    public static void handleGoldCase(final User user, final Account account,
                                      final ExchangeRate exchangeRate, final Integer timestamp) {
        ServicePlanFactory.PlanType currentType = user.getCurrentPlanType();
        double rate = exchangeRate.findExchangeRate("RON", account.getCurrency());
        if (currentType.equals(ServicePlanFactory.PlanType.gold)) {
            System.out.println("planul e deja gold");

        } else if (currentType.equals(ServicePlanFactory.PlanType.silver)) {
            handleGoldUpgrade(user, account, timestamp, rate, SILVER_TO_GOLD_AMOUNT);
        } else {
            handleGoldUpgrade(user, account, timestamp, rate, GOLD_AMOUNT);
        }
    }

    private static void handleGoldUpgrade(final User user, final Account account,
                                          final Integer timestamp, final double rate,
                                          final double goldAmount) {
        user.setCurrentPlanType(ServicePlanFactory.PlanType.gold);
        account.removeFunds(goldAmount * rate);
        ObjectNode goldUpgrade = new ObjectMapper().createObjectNode();
        goldUpgrade.put("accountIBAN", account.getIban());
        goldUpgrade.put("description", "Upgrade plan");
        goldUpgrade.put("newPlanType", "gold");
        goldUpgrade.put("timestamp", timestamp);
        user.getTransactions().add(goldUpgrade);
        account.getAccountTransaction().add(goldUpgrade);
    }
}
