package org.poo.bank;

import lombok.Getter;
import org.poo.commands.ExchangeRate;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.fileio.ExchangeInput;
import org.poo.payments.Payment;

import java.util.ArrayList;
import java.util.HashMap;

//Utility Class
public final class BankingInfo {
    private BankingInfo() {
        throw new UnsupportedOperationException("utility class");
    }
    @Getter
    private static ArrayList<User> users = new ArrayList<>();
    @Getter
    private static ExchangeRate exchangeRates = new ExchangeRate();
    @Getter
    private static HashMap<String, Commerciant> commerciants = new HashMap<>();
    @Getter
    private static ArrayList<Payment> payments = new ArrayList<>();
    @Getter
    private static HashMap<String, Account> bussinessAccounts = new HashMap<>();

    /**
     * this method resets the bankingInfo for each test
     */
    public static void reset() {
        users.clear();
        exchangeRates = new ExchangeRate();
        commerciants.clear();
        payments.clear();
    }

    /**
     * this method initiates the exchange rate map
     *
     * @param exchange
     */
    public static void initiateExchangeRate(final ExchangeInput[] exchange) {
        exchangeRates = new ExchangeRate(exchange);
    }
}
