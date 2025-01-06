package org.poo.payments;

import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;

public class AcceptSplitPayment {
    public static void execute(CommandInput input) {
        ArrayList<Payment> payments = BankingInfo.getPayments();
        ArrayList<User> users = BankingInfo.getUsers();
        for (Payment payment : payments) {
            for (String accountIBAN : payment.getAccounts()) {
                User user = FindCommands.findUserByEmail(input.getEmail(), users);
                Account account = FindCommands.findAccountByIBANAndUser(accountIBAN, user.getAccounts());
                if(account == null){
                    System.out.println("contul nu exista");
                    return;
                }
                if (payment.getType().equals(input.getSplitPaymentType()) && account.getIban().equals(accountIBAN)) {
                    //daca umarul userilor care au dat
                    payment.getAccounts().remove(accountIBAN);

                    if (payment.getAccounts().isEmpty()) {
                        SplitPayment.SplitPaymentStrategyFactory.executeStrategy(payment);
                        payments.remove(payment);
                        return;
                    }
                }
            }
        }
    }
}
