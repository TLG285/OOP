package org.poo.commands;

public class CreateCommands {
    public static String createStringAmount(Double amount, String unit) {
        return amount + " " + unit;
    }

    public static String createStringSplit(Double amount, String unit) {
        return "Split payment of " + amount + "0 " + unit;
    }
}
