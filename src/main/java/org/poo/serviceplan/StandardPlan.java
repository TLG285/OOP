package org.poo.serviceplan;

public class StandardPlan extends Plan {
    double commision = 0.2 / 100;

    @Override
    public double getCommision(double amount) {
        return amount * commision;
    }

    public double getCashBack(double amount) {
        int MIN_TRESHOLD = 100;
        int MED_TRESHOLD = 300;
        int MAX_TRESHOLD = 500;
        if (amount < MED_TRESHOLD && amount > MIN_TRESHOLD) {
            return 0.1 / 100;
        } else if (amount > MED_TRESHOLD && amount < MAX_TRESHOLD) {
            return 0.2 / 100;
        } else if (amount > MAX_TRESHOLD) {
            return 0.25 / 100;
        } else return 0.0;
    }
}
