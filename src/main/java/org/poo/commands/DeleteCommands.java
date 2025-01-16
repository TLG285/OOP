package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.bank.Card;
import org.poo.businessaccounts.BusinessAccount;
import org.poo.entities.User;

public final class DeleteCommands {
    private DeleteCommands() {
        throw new UnsupportedOperationException("Utility Class");
    }
    /**
     * @param iban deletes the account with iban given from user Accounts
     */
    public static void deleteAccountByIBAN(final User user, final String iban,
                                           final ArrayNode output, final int timestamp) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode deleteAccount = mapper.createObjectNode();
        for (int i = 0; i < user.getAccounts().size(); i++) {
            Account account = user.getAccounts().get(i);
            if (account.getIban().equals(iban) && !account.getClass().equals(BusinessAccount.class)) {
                deleteAccount.put("command", "deleteAccount");
                ObjectNode deleteContent = mapper.createObjectNode();
                if (account.getBalance() == 0) {
                    user.getAccounts().remove(i);
                    user.getAccounts().trimToSize();
                    deleteContent.put("success", "Account deleted");
                    deleteContent.put("timestamp", timestamp);
                } else {
                    ObjectNode transactionAdd = mapper.createObjectNode();
                    transactionAdd.put("description",
                        "Account couldn't be deleted -"
                              + " there are funds remaining");
                    transactionAdd.put("timestamp", timestamp);
                    account.getAccountTransaction().add(transactionAdd);
                    user.getTransactions().add(transactionAdd);
                    deleteContent.put("error",
                            "Account couldn't be deleted - "
                                    + "see org.poo.transactions for details");
                    deleteContent.put("timestamp", timestamp);
                }

                deleteAccount.put("output", deleteContent);
                deleteAccount.put("timestamp", timestamp);
                output.add(deleteAccount);
                return;
            }
        }
    }

    /**
     * @param cardNumber this method gets the user,
     * the cardNumber and iterates trough accounts, deleting the card
     * with the specified cardNumber
     * returns true if the card was succesfully deleted and false if it failed
     */
    public static void deleteCardByCardNumber(final User user, final String cardNumber,
                                              final Integer timestamp) {
        for (Account account : user.getAccounts()) {
            for (Card card : account.getCards()) {
                if (card.getCardNumber().equals(cardNumber)) {
                    account.getCards().remove(card);
                    account.getCards().trimToSize();
                    ObjectNode deleteResult = new ObjectMapper().createObjectNode();
                    deleteResult.put("timestamp", timestamp);
                    deleteResult.put("description", "The card has been destroyed");
                    deleteResult.put("cardHolder", user.getEmail());
                    deleteResult.put("card", cardNumber);
                    deleteResult.put("account", account.getIban());
                    user.getTransactions().add(deleteResult);
                    return;
                }
            }
        }
    }
}
