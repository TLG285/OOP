package org.poo.serviceplan;

public class StudentPlan extends Plan {
    @Override
    public double getCommision(double amount) {
        return commision;
    }

    public double getCashBack(double amount) {
        int MIN_TRESHOLD = 100;
        int MED_TRESHOLD = 300;
        int MAX_TRESHOLD = 500;
        if (amount <= MED_TRESHOLD && amount > MIN_TRESHOLD) {
            return 0.1 / 100;
        } else if (amount >= MED_TRESHOLD && amount < MAX_TRESHOLD) {
            return 0.2 / 100;
        } else if (amount >= MAX_TRESHOLD) {
            return 0.25 / 100;
        } else return 0.0;
    }
}
