package org.poo.serviceplan;

//am folosit factory pentru planuri
/**
 * This is a utility class that provides a method to create different types of service plans.
 * The class is designed to be non-instantiable, as it only provides static methods.
 *
 * The class is final to prevent subclassing.
 */
public final class ServicePlanFactory {
    private ServicePlanFactory() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    public enum PlanType {
        standard, student, silver, gold
    }
    /**
     * Factory method that creates a service plan based on the provided plan type.
     *
     * @param type The type of the service plan to create.
     * @return A {@link Plan} object that corresponds to the given {@code PlanType}.
     *         Returns {@code null} if an invalid {@code PlanType} is provided.
     */
    public static Plan createPlan(final PlanType type) {
        return switch (type) {
            case standard -> new StandardPlan();
            case student -> new StudentPlan();
            case silver -> new SilverPlan();
            case gold -> new GoldPlan();
            default -> null;
        };
    }
}
