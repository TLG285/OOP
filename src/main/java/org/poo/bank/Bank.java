package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.entities.User;

import java.util.ArrayList;

@Getter
@Setter
public class Bank {
    ArrayList<User> users;
    ArrayList<Account> accounts;

}
