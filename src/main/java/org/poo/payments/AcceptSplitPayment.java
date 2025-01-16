package org.poo.payments;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public final class AcceptSplitPayment {
    private AcceptSplitPayment() {
        throw new AssertionError("Non-instantiable class");
    }
    /**
     * Executes the logic for a user to accept a split payment.
     * If all users associated with the payment accept, the payment is processed.
     *
     * @param input  the {@link CommandInput} containing user and payment details
     * @param output the {@link ArrayNode} to store the result of the command execution
     */
    public static void execute(final CommandInput input, final ArrayNode output) {
        ArrayList<Payment> payments = BankingInfo.getPayments();
        ArrayList<User> users = BankingInfo.getUsers();
        User user = FindCommands.findUserByEmail(input.getEmail(), users);
        for (Payment payment : payments) {
            if (user == null) {
                ObjectNode acceptSplitNode = new ObjectMapper().createObjectNode();
                acceptSplitNode.put("command", input.getCommand());
                ObjectNode outputNode = new ObjectMapper().createObjectNode();
                outputNode.put("description ", "User not found");
                outputNode.put("timestamp", input.getTimestamp());
                acceptSplitNode.put("output", outputNode);
                acceptSplitNode.put("timestamp", input.getTimestamp());
                output.add(acceptSplitNode);
                return;
            }
            for (Account account : user.getAccounts()) {
                String accountIBAN = account.getIban();
                if (payment.getAccounts().contains(accountIBAN)
                        && payment.getType().equals(input.getSplitPaymentType())) {
                    payment.getAccountsCopy().remove(accountIBAN);
                    if (payment.getAccountsCopy().isEmpty()) {
                        SplitPayment.SplitPaymentStrategyFactory.executeStrategy(payment);
                        System.out.println("La timestamp " + input.getTimestamp()
                                + " s-a incheiat split payment cu numarul "
                                + payment.getTimestamp());
                        payments.remove(payment);
                    }
                    return;
                }
            }

        }
    }
}
