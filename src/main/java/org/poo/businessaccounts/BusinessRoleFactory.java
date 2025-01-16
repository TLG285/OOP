package org.poo.businessaccounts;

public final class BusinessRoleFactory {
    // Enum name corrected to follow the upper camel case convention
    public enum RoleType {
        MANAGER, OWNER, EMPLOYEE
    }

    // Private constructor to prevent instantiation
    private BusinessRoleFactory() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    /**
     * Returns the role type based on the provided string.
     *
     * @param role the role name as a string
     * @return the corresponding RoleType
     * @throws IllegalArgumentException if the role is invalid
     */
    public static RoleType returnRoleType(final String role) {
        return switch (role.toLowerCase()) {
            case "manager" -> RoleType.MANAGER;
            case "owner" -> RoleType.OWNER;
            case "employee" -> RoleType.EMPLOYEE;
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        };
    }

    /**
     * Creates a new role instance based on the provided role type and email.
     *
     * @param role the role type
     * @param email the email for the role
     * @throws IllegalArgumentException if the role type is invalid
     */
    public static void createRole(final RoleType role, final String email) {
        switch (role) {
            case MANAGER -> new BusinessVisitor.Manager(email);
            case OWNER -> new BusinessVisitor.Owner(email);
            case EMPLOYEE -> new BusinessVisitor.Employee(email);
            default -> throw new IllegalArgumentException("Invalid role");
        }
    }
}
