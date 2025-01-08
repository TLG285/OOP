package org.poo.businessaccounts;

public class BusinessVisitor {
    public interface BusinessAccountVisitor {
        void visit(BusinessAccount businessAccount);

        void visit(Owner owner);

        void visit(Manager manager);

        void visit(Employee employee);
    }

    public interface BusinessUser {
        void accept(BusinessAccountVisitor visitor);

        String getEmail();
    }

    public static class Owner implements BusinessUser {
        private String email;

        public Owner(String email) {
            this.email = email;
        }

        @Override
        public void accept(BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }
    }

    public static class Manager implements BusinessUser {
        private String email;

        public Manager(String email) {
            this.email = email;
        }

        @Override
        public void accept(BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }
    }

    public static class Employee implements BusinessUser {
        private String email;
        private double spendingLimit;

        public Employee(String email) {
            this.email = email;
            this.spendingLimit = 500.0;
        }

        @Override
        public void accept(BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }

        public double getSpendingLimit() {
            return spendingLimit;
        }

        public void setSpendingLimit(double spendingLimit) {
            this.spendingLimit = spendingLimit;
        }
    }

    public class BusinessAccountOperations implements BusinessAccountVisitor {

        @Override
        public void visit(BusinessAccount businessAccount) {
            System.out.println("Managing Business Account: " + businessAccount.getIban());
        }

        @Override
        public void visit(Owner owner) {
            System.out.println("Owner " + owner.getEmail() + " manages account settings.");
        }

        @Override
        public void visit(Manager manager) {
            System.out.println("Manager " + manager.getEmail() + " manages transactions.");
        }

        @Override
        public void visit(Employee employee) {
            System.out.println("Employee " + employee.getEmail() + " has a spending limit of " + employee.getSpendingLimit());
        }
    }


}
