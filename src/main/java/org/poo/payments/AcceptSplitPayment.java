package org.poo.payments;

import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;
import java.util.HashMap;

public class AcceptSplitPayment {
    public static void execute(CommandInput input) {
        ArrayList<Payment> payments = BankingInfo.getPayments();
        ArrayList<User> users = BankingInfo.getUsers();
        User user = FindCommands.findUserByEmail(input.getEmail(), users);
        for (Payment payment : payments) {
            if (user == null) {
                System.out.println("User-ul este nul la un accept split");
                return;
            }
            for (Account account : user.getAccounts()) {
                String accountIBAN = account.getIban();
                if (payment.getAccounts().contains(accountIBAN) && payment.getType().equals(input.getSplitPaymentType())) {
                    payment.getAccountsCopy().remove(accountIBAN);
                    if (payment.getAccountsCopy().isEmpty()) {
                        SplitPayment.SplitPaymentStrategyFactory.executeStrategy(payment);
                        payments.remove(payment);
                    }
                    return;
                }
            }

            //            for (String accountIBAN : payment.getAccounts()) {
//                User user = FindCommands.findUserByEmail(input.getEmail(), users);
//                Account account = FindCommands.findAccountByIBANAndAccounts(accountIBAN, user.getAccounts());
//                if(account == null) {
//                   break;
//                }
//                if ( payment.getType().equals(input.getSplitPaymentType()) && account.getIban().equals(accountIBAN)) {
//                    //daca umarul userilor care au dat
//                    payment.getAccounts().remove(accountIBAN);
//                    if (payment.getAccounts().isEmpty()) {
//                        SplitPayment.SplitPaymentStrategyFactory.executeStrategy(payment);
//                        payments.remove(payment);
//                    }
//                    return;
//                }
//            }
        }
    }
}
