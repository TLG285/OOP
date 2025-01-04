package org.poo.entities;

import lombok.Getter;
import lombok.Setter;
import org.poo.cashback.CashBack;
import org.poo.commands.ExecuteCommands;
import org.poo.fileio.CommerciantInput;

import java.util.HashMap;

@Getter
@Setter
public class Commerciant {
    String commerciant;
    Integer id;
    String account;
    String type;
    String cashBackStrategy;

    public Commerciant(CommerciantInput input) {
        commerciant = input.getCommerciant();
        id = input.getId();
        account = input.getAccount();
        type = input.getType();
        cashBackStrategy = input.getCashbackStrategy();
    }
}

