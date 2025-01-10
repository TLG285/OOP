package org.poo.entities;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.Getter;
import lombok.Setter;
import org.poo.bank.Account;
import org.poo.commands.CreateCommands;
import org.poo.fileio.UserInput;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.ArrayList;

@Setter
@Getter
public class User {
    private String firstName;
    private String lastName;
    private String email;
    private String birthDate;
    private String occupation;
    private ArrayList<Account> accounts;
    private ArrayNode transactions;
    private ServicePlanFactory.PlanType currentPlanType;
    private double businessSpent;
    private double businessDeposited;

    public User(final UserInput userInput) {
        this.firstName = userInput.getFirstName();
        this.lastName = userInput.getLastName();
        this.email = userInput.getEmail();
        this.accounts = new ArrayList<>();
        ObjectMapper mapper = new ObjectMapper();
        transactions = mapper.createArrayNode();
        this.birthDate = userInput.getBirthDate();
        this.occupation = userInput.getOccupation();
        if (this.occupation.equals("student")) {
            this.currentPlanType = ServicePlanFactory.PlanType.student;
        } else {
            this.currentPlanType = ServicePlanFactory.PlanType.standard;
        }
        this.businessDeposited = 0.0;
        this.businessSpent = 0.0;
    }

    public User() {
    }

    /**
     * @param account adds account to accounts
     */
    public void addAccount(final Account account) {
        this.accounts.add(account);
    }

    /**
     * function which returns the number of transactions
     *
     * @return
     */
    public Integer getNoOfTransactions(String type) {
        return CreateCommands.createTransactionsNumber(transactions, type);
    }

    /**
     * function which returns the spent amount sum
     *
     * @return
     */
    public double getSpendingThreshold() {
        return CreateCommands.createTransactionsAmountSum(transactions);
    }

    public void addBusinessSpent(Double businessSpent) {
        this.businessSpent += businessSpent;
    }

    public void addBusinessDeposited(Double businessDeposited) {
        this.businessDeposited += businessDeposited;
    }
}
