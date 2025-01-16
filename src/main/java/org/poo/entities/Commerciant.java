package org.poo.entities;

import lombok.Getter;
import lombok.Setter;
import org.poo.fileio.CommerciantInput;

@Getter
@Setter
public class Commerciant {
    private String commerciant;
    private Integer id;
    private String account;
    private String type;
    private String cashBackStrategy;

    public Commerciant(final CommerciantInput input) {
        commerciant = input.getCommerciant();
        id = input.getId();
        account = input.getAccount();
        type = input.getType();
        cashBackStrategy = input.getCashbackStrategy();
    }
}

