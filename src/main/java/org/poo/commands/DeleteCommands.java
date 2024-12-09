package org.poo.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Account;
import org.poo.entities.User;

public class DeleteCommands {
    /**
     * @param user
     * @param IBAN deletes the account with IBAN given from user Accounts
     */
    public static void deleteAccountByIBAN(User user, String IBAN, ArrayNode output, int timestamp) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode deleteAccount = mapper.createObjectNode();
        for (int i = 0; i < user.getAccounts().size(); i++) {
            Account account = user.getAccounts().get(i);
            if (account.getIBAN().equals(IBAN)) {
                user.getAccounts().remove(i);
                deleteAccount.put("command", "deleteAccount");
                ObjectNode deleteContent = mapper.createObjectNode();
                deleteContent.put("success", "Account deleted");
                deleteContent.put("timestamp", timestamp);
                deleteAccount.put("output", deleteContent);
                deleteAccount.put("timestamp", timestamp);
                output.add(deleteAccount);
                return;
            }
        }
    }
}
