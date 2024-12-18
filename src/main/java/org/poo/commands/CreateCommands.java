package org.poo.commands;

public class CreateCommands {

    public static String createStringAmount(Double amount, String unit) {
        return amount + " " + unit;
    }

    public static String createStringSplit(Double amount, String unit) {
        return "Split payment of " + amount + "0 " + unit;
    }

    public static String createStringSplitPaymentError(String IBAN) {
        return "Account " + IBAN + " has insufficient funds for a split payment.";
    }

    public static String createStringSplitPaymentDescription(double amount, String currency) {
        return "Split payment of " + amount + " " + currency;
    }
}
