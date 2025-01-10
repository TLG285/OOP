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

public class RejectSplitPayment {
    public static void execute(CommandInput input, ArrayNode output) {
        ArrayList<Payment> payments = BankingInfo.getPayments();
        ArrayList<User> users = BankingInfo.getUsers();
        User user = FindCommands.findUserByEmail(input.getEmail(), users);
        for (Payment payment : payments) {
            ObjectNode rejectNode = new ObjectMapper().createObjectNode();
            if (user == null) {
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
            for (Account account : user.getAccounts()) {
                String accountIBAN = account.getIban();
                if (payment.getAccounts().contains(accountIBAN) && payment.getType().equals(input.getSplitPaymentType())) {
                    handleRejectPaymentNode(payment, accountIBAN);
                    payments.remove(payment);
                    return;
                }
            }
        }
    }

    private static void handleRejectPaymentNode(Payment input, String problemIBAN) {
        // Logică pentru gestionarea fondurilor insuficiente
        // Logică pentru gestionarea fondurilor insuficiente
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
        splitPaymentDescription.put("description", "Split payment of " + String.format("%.2f", input.getAmount()) + " " + input.getCurrency());
        splitPaymentDescription.put("error", "One user rejected the payment.");
        ArrayNode involvedAccounts = new ObjectMapper().createArrayNode();
        for (String accountIBAN : input.getAccounts()) {
            involvedAccounts.add(accountIBAN);
        }
        splitPaymentDescription.put("involvedAccounts", involvedAccounts);

        splitPaymentDescription.put("splitPaymentType", input.getType());
        splitPaymentDescription.put("timestamp", input.getTimestamp());
        for (String IBAN : input.getAccounts()) {
            User user = FindCommands.findUserByIBANAndUsers(IBAN, BankingInfo.getUsers());
            assert user != null;
            Account account = FindCommands.findAccountByIBANAndAccounts(IBAN, user.getAccounts());
            user.getTransactions().add(splitPaymentDescription);
            account.getAccountTransaction().add(splitPaymentDescription);
            user.setTransactions(SortCommands.sortJsonByTimestamp(user.getTransactions()));
            account.setAccountTransaction(SortCommands.sortJsonByTimestamp(account.getAccountTransaction()));

        }
    }
}
