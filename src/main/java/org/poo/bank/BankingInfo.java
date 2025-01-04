package org.poo.bank;

import lombok.Getter;
import org.poo.entities.Commerciant;
import org.poo.entities.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

//Utility Class
public class BankingInfo {
    @Getter
    private static ArrayList<User> users = new ArrayList<>();
    @Getter
    private static HashMap<String, Commerciant> commerciants = new HashMap<>();

    public static void reset() {
        users.clear();
        commerciants.clear();
    }
}
