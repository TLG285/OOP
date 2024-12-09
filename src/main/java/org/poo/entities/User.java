package org.poo.entities;

import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.fileio.UserInput;

import java.util.ArrayList;

@Setter
@Getter
public class User {
    String firstName;
    String lastName;
    String email;
    ArrayList<Account> accounts;
    public User(UserInput userInput) {
        this.firstName = userInput.getFirstName();
        this.lastName = userInput.getLastName();
        this.email = userInput.getEmail();
        this.accounts = new ArrayList<>();
    }

    public void addAccount(Account account) {
        this.accounts.add(account);
    }

}
