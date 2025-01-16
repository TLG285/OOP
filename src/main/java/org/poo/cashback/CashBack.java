package org.poo.cashback;

import org.poo.bank.Account;
import org.poo.bank.BankingInfo;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.HashMap;

//am folosit strategy si factory
public class CashBack {

    public interface CashBackStrategy {
        public double getCashBack(User user, Account account, Commerciant commerciant);
    }

    public static class nrOfTransactions implements CashBackStrategy {
        @Override
        public double getCashBack(User user, Account account, Commerciant commerciant) {
            String type = commerciant.getType();

            switch (type) {
                case "Food":
                    if (account.getNoOfTransactions("Food").equals(2)) {
                        return 2.0 / 100;
                    }
                    break;
                case "Clothes":
                    if (account.getNoOfTransactions("Clothes").equals(5)) {
                        return 5.0 / 100;
                    }
                    break;
                case "Tech":
                    if (account.getNoOfTransactions("Tech").equals(10)) {
                        return 10.0 / 100;
                    }
                    break;
                default:
                    return 0.0;
            }
            return 0.0;
        }
    }

    public static class spendingThreshold implements CashBackStrategy {
        @Override
        public double getCashBack(User user, Account account, Commerciant commerciant) {
            Double amount = account.getSpendingThreshold(commerciant);
            Double amountInRon = amount *
                    BankingInfo.getExchangeRates().findExchangeRate(account.getCurrency(), "RON");
            switch (user.getCurrentPlanType()) {
                case standard, student:
                    return executeStandardCashBack(amountInRon);
                case silver:
                    return executeSilverCashBack(amountInRon);
                case gold:
                    return executeGoldCashBack(amountInRon);
                default:
                    return 0.0;
            }
        }

        private double executeGoldCashBack(double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.gold;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);

        }

        private double executeSilverCashBack(double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.silver;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);
        }

        private double executeStandardCashBack(double amount) {
            ServicePlanFactory.PlanType planType = ServicePlanFactory.PlanType.standard;
            Plan plan = ServicePlanFactory.createPlan(planType);
            assert plan != null;
            return plan.getCashBack(amount);
        }
    }

}
