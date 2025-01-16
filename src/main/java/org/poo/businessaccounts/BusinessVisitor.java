package org.poo.businessaccounts;

public final class BusinessVisitor {
    private BusinessVisitor() {
        throw new UnsupportedOperationException("Utility class");
    }

    public interface BusinessAccountVisitor {
        /**
         * @param businessAccount
         */
        void visit(BusinessAccount businessAccount);

        /**
         * @param owner
         */
        void visit(Owner owner);

        /**
         * @param manager
         */
        void visit(Manager manager);

        /**
         * @param employee
         */
        void visit(Employee employee);
    }

    public interface BusinessUser {
        /**
         * @return
         */
        void accept(BusinessAccountVisitor visitor);

        /**
         * @return
         */
        String getEmail();
    }

    public static final double DEFAULT_SPENDING_LIMIT = 500.0;

    // If these classes are not designed for extension, mark them as final
    public static final class Owner implements BusinessUser {
        private String email;

        public Owner(final String email) {
            this.email = email;
        }

        @Override
        public void accept(final BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }
    }

    public static final class Manager implements BusinessUser {
        private String email;

        public Manager(final String email) {
            this.email = email;
        }

        @Override
        public void accept(final BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }
    }

    public static final class Employee implements BusinessUser {
        private String email;
        private double spendingLimit;

        public Employee(final String email) {
            this.email = email;
            this.spendingLimit = DEFAULT_SPENDING_LIMIT;
        }

        @Override
        public void accept(final BusinessAccountVisitor visitor) {
            visitor.visit(this);
        }

        @Override
        public String getEmail() {
            return email;
        }

        public double getSpendingLimit() {
            return spendingLimit;
        }

        public void setSpendingLimit(final double spendingLimit) {
            this.spendingLimit = spendingLimit;
        }
    }

    public final class BusinessAccountOperations implements BusinessAccountVisitor {

        @Override
        public void visit(final BusinessAccount businessAccount) {
            System.out.println("Managing Business Account: " + businessAccount.getIban());
        }

        @Override
        public void visit(final Owner owner) {
            System.out.println("Owner " + owner.getEmail() + " manages account settings.");
        }

        @Override
        public void visit(final Manager manager) {
            System.out.println("Manager " + manager.getEmail() + " manages transactions.");
        }

        @Override
        public void visit(final Employee employee) {
            System.out.println("Employee " + employee.getEmail() + " has a spending limit of "
                    + employee.getSpendingLimit());
        }
    }
}
