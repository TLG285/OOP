package org.poo.cashback;

import org.poo.entities.User;

import java.util.ArrayList;

public class ValidateCashBack {
    /**
     * returns if the cashback should be applied or not based on the previous discounts
     * @param discounts
     * @param currentDiscount
     * @return
     */
    public static boolean applyCashBack(ArrayList<Double> discounts, Double currentDiscount) {
        if(discounts == null || discounts.isEmpty()){
            return true;
        }
        for (Double discount : discounts) {
            if (discount.equals(currentDiscount)) {
                return false;
            }
        }
        return true;
    }

}