package org.poo.serviceplan;

//am folosit factory pentru planuri

public class ServicePlanFactory {
    public enum PlanType {
        standard, student, silver, gold
    }

    public static Plan createPlan(PlanType type) {
        switch (type) {
            case standard:
                return new StandardPlan();
            case student:
                return new StudentPlan();
            case silver:
                return new SilverPlan();
            case gold:
                return new GoldPlan();
            default:
                return null;
        }
    }
}
