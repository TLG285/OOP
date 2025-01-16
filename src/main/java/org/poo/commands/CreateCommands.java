package org.poo.commands;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.bank.Card;
import org.poo.bank.OneTimeCard;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.CommandInput;
import org.poo.find.FindCommands;

import java.util.ArrayList;
import java.util.HashMap;

public final class CreateCommands {
    private static final double MAX_TRANSACTION_LIMIT = 1e8;
    private static final double MAX_AMOUNT_LIMIT = 0.9999;

    private CreateCommands() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Creates a new card for the specified user and account.
     *
     * @param command The command input containing user email and account
     *                information.
     * @param users   The list of all users.
     * @return An ObjectNode containing details of the newly created card or
     * {@code null} if the user or account is not found.
     */
    public static ObjectNode createCard(final CommandInput command,
                                        final ArrayList<User> users) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        if (user != null) {
            Account account =
                    FindCommands.findAccountByIBANAndAccounts(command.getAccount(),
                            user.getAccounts());
            Card newCard = new Card(command.getEmail());
            assert account != null;
            account.addCard(newCard);
            SetCommands.setCardStatus(newCard, "active");
            ObjectNode cardDetails = new ObjectMapper().createObjectNode();
            cardDetails.put("timestamp", command.getTimestamp());
            cardDetails.put("description", "New card created");
            cardDetails.put("card", account.getCards().getLast().getCardNumber());
            cardDetails.put("cardHolder", command.getEmail());
            cardDetails.put("account", command.getAccount());
            user.getTransactions().add(cardDetails);
            account.getAccountTransaction().add(cardDetails);
            return cardDetails;
        }
        return null;
    }

    /**
     * Creates a new one-time card for the specified user and account.
     *
     * @param command The command input containing user email and account information.
     * @param users   The list of all users.
     */
    public static void createOneTimeCard(final CommandInput command,
                                         final ArrayList<User> users) {
        User user = FindCommands.findUserByEmail(command.getEmail(), users);
        assert user != null;
        Account account =
                FindCommands.findAccountByIBANAndAccounts(command.getAccount(),
                        user.getAccounts());
        OneTimeCard newOneTimeCard = new OneTimeCard(command.getEmail());
        if (account != null) {
            account.addOneTimeCard(newOneTimeCard);
            SetCommands.setCardStatus(newOneTimeCard, "active");
            ObjectNode cardDetails = new ObjectMapper().createObjectNode();
            cardDetails.put("timestamp", command.getTimestamp());
            cardDetails.put("description", "New card created");
            cardDetails.put("card", account.getCards().getLast().getCardNumber());
            cardDetails.put("cardHolder", command.getEmail());
            cardDetails.put("account", command.getAccount());
            user.getTransactions().add(cardDetails);
            account.getAccountTransaction().add(cardDetails);
        }
    }

    /**
     * Creates a string representation of an amount with its currency unit.
     *
     * @param amount The amount to format.
     * @param unit   The currency unit.
     * @return A formatted string representation of the amount.
     */
    public static String createStringAmount(final Double amount,
                                            final String unit) {
        return amount + " " + unit;
    }

    /**
     * Creates a string representation for a split payment description.
     *
     * @param amount The amount of the split payment.
     * @param unit   The currency unit.
     * @return A formatted string indicating the split payment.
     */
    public static String createStringSplit(final Double amount,
                                           final String unit) {
        return "Split payment of " + amount + "0 " + unit;
    }

    /**
     * Creates an error message for insufficient funds during a split payment.
     *
     * @param iban The iban of the account.
     * @return A formatted string describing the error.
     */
    public static String createStringSplitPaymentError(final String iban) {
        return "Account " + iban + " has insufficient funds for a split payment.";
    }

    /**
     * Creates a description string for a successful split payment.
     *
     * @param amount   The amount of the split payment.
     * @param currency The currency unit.
     * @return A formatted string indicating the split payment details.
     */
    public static String createStringSplitPaymentDescription(final double amount,
                                                             final String currency) {
        return "Split payment of " + amount + "0 " + currency;
    }

    /**
     * Creates a description string for a change in the interest rate.
     *
     * @param amount The new interest rate.
     * @return A formatted string describing the interest rate change.
     */
    public static String createStringInterestChange(final double amount) {
        return "Interest rate of the account changed to " + amount;
    }

    /**
     * function that aproximates the conversion
     *
     * @param amount
     * @return
     */
    public static double createFormatConversion(final double amount) {
        return amount;
    }

    /**
     * function that aproximates the amount
     *
     * @param amount
     * @return
     */
    public static double createFormatAmount(final double amount) {
        double fractionalPart = Math.abs(amount - Math.floor(amount));
        if (fractionalPart > MAX_AMOUNT_LIMIT) {
            int rounded = (int) Math.ceil(amount);
            return (rounded);
        } else {
            return Math.round(amount * 100.0) / 100.0;
        }

    }

    public static double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    /**
     * function which returns the sum of the transactions amounts
     *
     * @param transactions
     * @return
     */
    public static double createTransactionsAmountSum(final ArrayNode transactions, Commerciant commerciant) {
        double totalAmount = 0;
        for (JsonNode transaction : transactions) {
            if (transaction.has("amount") && transaction.has("commerciant")) {
                HashMap<String, Commerciant> commerciants = BankingInfo.getCommerciants();
                String commerciantName = transaction.get("commerciant").asText();
                if (commerciant.getCommerciant().equals(commerciantName)) {
                    totalAmount += transaction.get("amount").asDouble();
                }
            }
        }
        return totalAmount;
    }

    /**
     * this function calculates the total number of transactions
     *
     * @param transactions
     * @return
     */
    public static int createTransactionsNumber(final ArrayNode transactions, String type) {
        int transactionsNumber = 0;
        HashMap<String, Commerciant> commerciants = BankingInfo.getCommerciants();
        for (JsonNode transaction : transactions) {
            if (transaction.has("amount") && transaction.get("amount").isNumber()) {
                Commerciant commerciant = commerciants.get(transaction.get("commerciant").asText());
                if (commerciant.getType().equals(type)) {
                    transactionsNumber += 1;
                }
            }
        }
        return transactionsNumber;
    }

}
