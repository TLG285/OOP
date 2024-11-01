import java.util.Scanner;

class Employee {

    // TODO[1]: Add fields (private: name, salary, age)
    private String name;
    private double salary;
    private int age;

    // TODO[1]: Add constructor with all parameters

    public Employee(String name, double salary, int age) {
        this.name = name;
        this.salary = salary;
        this.age = age;
    }

    // TODO[1]: Add getters and setters for all fields

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    // TODO[2]: Implement calculateBonus method that returns 5% of salary
    public double calculateBonus() {
        return salary * 0.05;
    }

    // TODO[1]: Override toString method to print Employee details
    // Expected output: Name: John, Salary: 5000.0, Age: 35
    @Override
    public String toString() {
        return "Name: " + name + ", Salary: " + salary + ", Age: " + age;
    }

    // TODO[3]: Add a method to validate employee details (salary > 0, age >= 18)
    // Expected output: "Salary cannot be negative."
    // Expected output: "Employee age must be 18 or older."
    public void validateEmployee() {
        if (salary < 0) {
            System.out.println("Salary cannot be negative.");
        }
        if (age < 18) {
            System.out.println("Employee age must be 18 or older.");
        }
    }


    // TODO[3]: Add a method to show specific details for each employee type
    // Expected output: "Employee details: "
    public String showDetails() {
        return "Employee details: ";
    }

    // TODO[6]: Add a method to compare the salary of the current employee with another employee
    // Expected return: 1 if current employee has a higher salary, 0 if equal, -1 if lower
    public int compareSalary(Employee emp) {
        if (salary > emp.getSalary()) {
            return 1;
        } else if (salary < emp.getSalary()) {
            return -1;
        }
        return 0;
    }

}

class Manager extends Employee {
    //pentru task 4:
    private int employees;

    public int getEmployees() {
        return employees;
    }

    public void setEmployeesManaged(int employees) {
        this.employees = employees;
    }


    // TODO[3]: Add a field for the number of employees managed and its getter and setter

    // TODO[1]: Constructor for Manager (calling super for Employee fields)
    public Manager(String name, double salary, int age) {
        super(name, salary, age);
    }
    // TODO[3]: Add a constructor to include employeesManaged


    // TODO[2]: Implement calculateBonus for Manager (20% of salary)

    @Override
    public double calculateBonus() {
        return getSalary() * 0.2;
    }

    // TODO[1]: Override toString to include Manager-specific details
    // Expected output: Name: John, Salary: 5000.0, Age: 35 [Position: Manager]

    @Override
    public String toString() {
        return super.toString() + " [Position: Manager]";
    }

    // TODO[3]: Override showDetails to include Manager-specific details
    // Expected output: Manager of 5 employees

    // TODO[4]: Override validateEmployee to check if employeesManaged < 1
    // Expected output: "Number of employees managed must be 1 or greater."
    public Manager(String name, double salary, int age, int employees) {
        super(name, salary, age);
        this.employees = employees;
    }

    @Override
    public String showDetails() {
        return super.showDetails() + "Manager of " + employees + " employees";
    }

    // TODO[5]: Overload calculateBonus to include a bonus for the number of employees managed
    // Expected output: salary * 0.20 + employeesManaged * 5
    public double calculateBonus(int bonus) {
        return calculateBonus() + bonus * employees;
    }

    @Override
    public void validateEmployee() {
        if (employees < 1) {
            System.out.println("Number of employees managed must be 1 or greater.");
        }
    }
}

class Developer extends Employee {
    private int projects;

    public int getProjects() {
        return projects;
    }

    public void setProjects(int projects) {
        this.projects = projects;
    }

    public Developer(String name, double salary, int age, int projects) {
        super(name, salary, age);
        this.projects = projects;
    }
    // TODO[3]: Add a field for the number of projects completed and its getter and setter

    // TODO[1]: Constructor for Developer (calling super for Employee fields)
    public Developer(String name, double salary, int age) {
        super(name, salary, age);
    }
    // TODO[3]: Add a constructor to include projects

    // TODO[2]: Implement calculateBonus for Developer (15% of salary)

    @Override
    public double calculateBonus() {
        return getSalary() * 0.15;
    }

    // TODO[1]: Override toString to include Developer-specific details
    // Expected output: Name: Alice, Salary: 4500.0, Age: 30 [Position: Developer]
    @Override
    public String toString() {
        return super.toString() + " [Position: Developer]";
    }
    // TODO[3]: Override showDetails to include Developer-specific details
    // Expected output: Developer with 5 projects

    // TODO[4]: Override validateEmployee to check if projects < 1
    // Expected output: "Number of projects must be 1 or greater."

    @Override
    public String showDetails() {
        return super.showDetails() + "Developer with " + projects + " projects";
    }

    // TODO[5]: Overload calculateBonus to include a bonus for the number of projects

    @Override
    public void validateEmployee() {
        if (projects < 1) {
            System.out.println("Number of projects must be 1 or greater.");
        }
    }

    public double calculateBonus(int bonus) {
        return calculateBonus() + bonus * projects;
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int task = scanner.nextInt();

        // TODO: Uncomment code when implementing each task

        switch (task) {
            case 1:
                // 1p
                // Task 1: Create an Employee and print their details
                Employee emp = new Manager("John", 5000, 35);
                System.out.println(emp);
                break;

            case 2:
                // 1p
                // Task 2: Create a Developer and a Manager and print their bonuses
                Developer dev = new Developer("Alice", 4500, 30);
                Manager mgr = new Manager("Bob", 6000, 45);
                System.out.println("Developer bonus: " + dev.calculateBonus());
                System.out.println("Manager bonus: " + mgr.calculateBonus());

                break;

            case 3:
                // 1p
//                 Task 3: Test validation method for exceptions (negative salary and age < 18)
                Employee emp1 = new Employee("Dave", -5000, 25);
                Employee emp2 = new Employee("Dave", 5000, 16);
                emp1.validateEmployee();
                emp2.validateEmployee();

                break;

            case 4:
                // 2p
                // Task 4: Test polymorphism by storing Employees in an array and printing each
                Employee[] employees = new Employee[]{
                        new Developer("Eva", 4500, 30, 5),
                        new Manager("Frank", 5000, 40, 7)
                };
                for (Employee e : employees) {
                    System.out.println(e);
                    System.out.println("Bonus: " + e.calculateBonus());
                    System.out.println(e.showDetails());
                }
                break;
            case 5:
                // 2p
                // Task 5: Test project validation for Developer and Manager
                Developer dev1 = new Developer("Alice", 4500, 30);
                dev1.setProjects(-5);
                Manager mgr1 = new Manager("Bob", 6000, 45);
                mgr1.setEmployeesManaged(-10);
                dev1.validateEmployee();
                mgr1.validateEmployee();
                break;

            case 6:
                // 2p
                // Task 6: Test overloaded calculateBonus method for Developer and Manager
                Developer dev2 = new Developer("Alice", 4500, 30);
                dev2.setProjects(5);
                Manager mgr2 = new Manager("Bob", 6000, 45);
                mgr2.setEmployeesManaged(5);
                System.out.println("Developer bonus: " + dev2.calculateBonus(20));
                System.out.println("Manager bonus: " + mgr2.calculateBonus(10));

                break;

            case 7:
                // 1p
                // Task 7: Compare salaries
                Employee emp7 = new Developer("Dave", 4500, 20);
                Employee emp8 = new Manager("Mike", 5000, 20);
                int compareResult = emp7.compareSalary(emp8);
                if (compareResult == 1) {
                    System.out.println(emp7.getName() +  " has a higher salary.");
                } else if (compareResult == 0) {
                    System.out.println("Both employees have the same salary.");
                } else {
                    System.out.println(emp8.getName() + " has a higher salary.");
                }

                break;

        }
    }
}
