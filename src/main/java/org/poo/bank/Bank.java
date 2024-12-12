package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.commands.ExchangeRate;
import org.poo.entities.User;

import java.util.ArrayList;

@Getter
@Setter
public class Bank {
    ArrayList<User> users;
    ArrayList<ExchangeRate> exchangeRate;

}
