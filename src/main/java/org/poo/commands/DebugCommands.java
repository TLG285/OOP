package org.poo.commands;

import org.poo.bank.Account;
import org.poo.entities.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.bank.Card;
import org.poo.fileio.CommandInput;

import java.util.ArrayList;

import static org.poo.commands.CreateCommands.roundToTwoDecimals;

public final class DebugCommands {
    private DebugCommands() {
        throw new UnsupportedOperationException("Utility Class");
    }

    /**
     * Prints user details, including account and card information, in a structured JSON format.
     *
     * @param users  The list of users to process.
     * @param output The ArrayNode where the output will be appended.
     * @param input  The command input containing the timestamp.
     */
    public static void printUsers(final ArrayList<User> users, final ArrayNode output,
                                  final CommandInput input) {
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
                accountInfo.put("IBAN", account.getIban());
                accountInfo.put("balance", roundToTwoDecimals(account.getBalance()));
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

    /**
     * method that adds the Object node generated with the detTransactions method
     * to the output
     */
    public static void printTransactions(final User user, final ArrayNode output) {
        output.add(user.getTransactions());
    }


}
