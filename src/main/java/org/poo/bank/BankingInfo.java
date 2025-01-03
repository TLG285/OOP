package org.poo.bank;

import lombok.Getter;
import lombok.Setter;
import org.poo.entities.Commerciant;
import org.poo.entities.User;

import java.util.ArrayList;
import java.util.HashMap;

@Getter
@Setter
public class BankingInfo {
    ArrayList<User> users;
    HashMap<String, Commerciant> commerciants;

    public BankingInfo(ArrayList<User> users,
                       HashMap<String, Commerciant> commerciants) {
        this.users = users;
        this.commerciants = commerciants;
    }

}
