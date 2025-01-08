package org.poo.businessaccounts;

public class BusinessRoleFactory {
    public enum roleType {manager, owner, employee}

    public static roleType returnRoleType(String role) {
        return switch (role) {
            case "manager" -> roleType.manager;
            case "owner" -> roleType.owner;
            case "employee" -> roleType.employee;
            default -> throw new IllegalArgumentException("Invalid role: " + role);
        };
    }

    public static void createRole(roleType role, String email) {
        switch (role) {
            case manager -> new BusinessVisitor.Manager(email);
            case owner -> new BusinessVisitor.Owner(email);
            case employee -> new BusinessVisitor.Employee(email);
            default -> throw new IllegalArgumentException("Invalid role");
        }
    }
}
