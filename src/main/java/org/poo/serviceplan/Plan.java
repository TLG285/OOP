package org.poo.serviceplan;

public class Plan {
    double commision = 0.0;

    public double getCommision(final double amount) {
        return 0.0;
    }

    public double getCashBack(double amount) {
        int MIN_TRESHOLD = 100;
        int MED_TRESHOLD = 300;
        int MAX_TRESHOLD = 500;
        if (amount <= MED_TRESHOLD && amount > MIN_TRESHOLD) {
            return 0.5 / 100;
        } else if (amount >= MED_TRESHOLD && amount < MAX_TRESHOLD) {
            return 0.55 / 100;
        } else if (amount >= MAX_TRESHOLD) {
            return 0.7 / 100;
        } else return 0.0;
    }
}
