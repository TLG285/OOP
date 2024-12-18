package org.poo.entities;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.fileio.UserInput;

import java.util.ArrayList;

@Setter
@Getter
public class User {
    private String firstName;
    private String lastName;
    private String email;
    private ArrayList<Account> accounts;
    private ArrayNode transactions;

    public User(final UserInput userInput) {
        this.firstName = userInput.getFirstName();
        this.lastName = userInput.getLastName();
        this.email = userInput.getEmail();
        this.accounts = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        transactions = mapper.createArrayNode();
    }

    public User() {
    }

    /**
     *
     * @param account
     * adds account to accounts
     */
    public void addAccount(final Account account) {
        this.accounts.add(account);
    }

}
