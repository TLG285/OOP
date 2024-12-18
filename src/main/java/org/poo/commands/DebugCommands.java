package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Card;
import org.poo.fileio.CommandInput;

import java.math.BigDecimal;
import java.util.ArrayList;

public class DebugCommands {
    /**
     * @param users  - array-ul de useri prin care trebuie sa iterez
     * @param output - formatul json
     *               metoda are ca rol generarea output-ului json pentru userii din program
     */

    public static void printUsers(ArrayList<User> users, ArrayNode output, CommandInput input) {
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode command = mapper.createObjectNode();
        command.put("command", "printUsers");
        ArrayNode outputArray = mapper.createArrayNode();
        for (User user : users) {
            ObjectNode userNode = mapper.createObjectNode();
            userNode.put("firstName", user.getFirstName());
            userNode.put("lastName", user.getLastName());
            userNode.put("email", user.getEmail());
            ArrayNode accountsInfo = mapper.createArrayNode();

            for (Account account : user.getAccounts()) {
                ObjectNode accountInfo = mapper.createObjectNode();
                accountInfo.put("IBAN", account.getIBAN());
                accountInfo.put("balance", account.getBalance());
                accountInfo.put("currency", account.getCurrency());
                accountInfo.put("type", account.getType());
                ArrayNode cardsInfo = mapper.createArrayNode();
                for (Card card : account.getCards()) {
                    ObjectNode cardInfo = mapper.createObjectNode();
                    cardInfo.put("cardNumber", card.getCardNumber());
                    cardInfo.put("status", card.getStatus());
                    cardsInfo.add(cardInfo);
                }
                accountInfo.put("cards", cardsInfo);
                accountsInfo.add(accountInfo);
            }
            userNode.put("accounts", accountsInfo);
            outputArray.add(userNode);
        }
        command.put("output", outputArray);
        command.put("timestamp", input.getTimestamp());
        output.add(command);

    }

    public static void printTransactions(User user, ArrayNode output) {
        output.add(user.getTransactions());

    }


}
