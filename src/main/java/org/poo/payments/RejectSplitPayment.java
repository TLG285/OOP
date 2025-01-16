package org.poo.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.commands.SortCommands;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public final class RejectSplitPayment {

    private RejectSplitPayment() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Executes the reject split payment command.
     *
     * @param input the command input
     * @param output the array node to store results
     */
    public static void execute(final CommandInput input, final ArrayNode output) {
        ArrayList<Payment> payments = BankingInfo.getPayments();
        ArrayList<User> users = BankingInfo.getUsers();
        User user = FindCommands.findUserByEmail(input.getEmail(), users);

        if (user == null) {
            ObjectNode rejectNode = new ObjectMapper().createObjectNode();
            rejectNode.put("command", input.getCommand());

            ObjectNode outputNode = new ObjectMapper().createObjectNode();
            outputNode.put("description", "User not found");
            outputNode.put("timestamp", input.getTimestamp());

            rejectNode.put("output", outputNode);
            rejectNode.put("timestamp", input.getTimestamp());

            output.add(rejectNode);
            System.out.println("User-ul este nul la un accept split");
            return;
        }

        for (Payment payment : payments) {
            for (Account account : user.getAccounts()) {
                String accountIban = account.getIban();
                if (payment.getAccounts().contains(accountIban)
                        && payment.getType().equals(input.getSplitPaymentType())) {
                    handleRejectPaymentNode(payment, accountIban);
                    payments.remove(payment);
                    return;
                }
            }
        }
    }

    private static void handleRejectPaymentNode(final Payment input, final String problemIban) {
        if (input == null) {
            return;
        }

        ObjectNode splitPaymentDescription = new ObjectMapper().createObjectNode();
        ArrayNode amountForUsers = new ObjectMapper().createArrayNode();

        for (Double amount : input.getAmounts()) {
            amountForUsers.add(amount);
        }

        splitPaymentDescription.put("amountForUsers", amountForUsers);
        splitPaymentDescription.put("currency", input.getCurrency());
        splitPaymentDescription.put(
                "description",
                "Split payment of " + String.format("%.2f", input.getAmount())
                        + " " + input.getCurrency()
        );
        splitPaymentDescription.put("error", "One user rejected the payment.");

        ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
        for (String accountIban : input.getAccounts()) {
            involvedAccounts.add(accountIban);
        }

        splitPaymentDescription.put("involvedAccounts", involvedAccounts);
        splitPaymentDescription.put("splitPaymentType", input.getType());
        splitPaymentDescription.put("timestamp", input.getTimestamp());

        for (String iban : input.getAccounts()) {
            User user = FindCommands.findUserByIbanAndUsers(iban, BankingInfo.getUsers());
            assert user != null;
            Account account = FindCommands.findAccountByIbanAndAccounts(iban, user.getAccounts());
            user.getTransactions().add(splitPaymentDescription);
            account.getAccountTransaction().add(splitPaymentDescription);
            user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
            account.setAccountTransaction(SortCommands.sortJsonByTimestamp(
                    account.getAccountTransaction()));
        }
    }
}
