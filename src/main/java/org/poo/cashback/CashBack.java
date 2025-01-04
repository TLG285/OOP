package org.poo.cashback;

import org.poo.bank.BankingInfo;
import org.poo.entities.Commerciant;
import org.poo.entities.User;
import org.poo.serviceplan.Plan;
import org.poo.serviceplan.ServicePlanFactory;

import java.util.HashMap;

//am folosit strategy si factory
public class CashBack {

    public interface CashBackStrategy {
        public double getCashBack(User user, Commerciant commerciant, double amount);
    }

    public static class nrOfTransactions implements CashBackStrategy {
        @Override
        public double getCashBack(User user, Commerciant commerciant, double amount) {
            String type = commerciant.getType();

            switch (type) {
                case "Food":
                    if (user.getNoOfTransactions("Food").equals(2)) {
                        return 2.0 / 100;
                    }
                    break;
                case "Clothes":
                    if (user.getNoOfTransactions("Clothes").equals(5)) {
                        return 5.0 / 100;
                    }
                    break;
                case "Tech":
                    if (user.getNoOfTransactions("Tech").equals(10)) {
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
        public double getCashBack(User user, Commerciant commerciant, double amount) {
            switch (user.getCurrentPlanType()) {
                case standard, student:
                    return executeStandardCashBack(amount);
                case silver:
                    return executeSilverCashBack(amount);
                case gold:
                    return executeGoldCashBack(amount);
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
