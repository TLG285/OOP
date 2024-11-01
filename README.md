# LAB04-POO - Object-Oriented Programming Exercises

## Overview

This lab assignment involves creating a class hierarchy to model `Employee` entities with specialized subclasses `Manager` and `Developer`. Each task adds functionality to the classes, such as setting up constructors, implementing methods, and handling validation.

### Problem Statement

The goal is to implement the following tasks, focusing on object-oriented principles, encapsulation, and method overriding. Each task is worth a specified number of points, totaling 10 points.

---

## Tasks

### Task 1 [1p]
1. In the `Employee` class:
   - Add three private fields: 
     - `name` (String)
     - `salary` (double)
     - `age` (int)
   - Implement a constructor that accepts all three parameters and initializes these fields.
   - Create getter and setter methods for each field.

2. In both child classes (`Manager` and `Developer`):
   - Add constructors that call the superclass (`Employee`) constructor using `super`.

3. Override the `toString` method in each class to display:
   - **For `Employee`**: `"Name: name, Salary: salary, Age: age"`
   - **For `Manager`**: `"Name: name, Salary: salary, Age: age [Position: Manager]"`
   - **For `Developer`**: `"Name: name, Salary: salary, Age: age [Position: Developer]"`

### Task 2 [1p]
1. In the `Employee` class:
   - Implement the `calculateBonus` method to return `salary * 0.05`.

2. Override the `calculateBonus` method in each subclass:
   - **For `Manager`**: Bonus is `salary * 0.2`.
   - **For `Developer`**: Bonus is `salary * 0.15`.

### Task 3 [1p]
1. In the `Employee` class:
   - Implement the `validateEmployee` method, checking:
     - `salary > 0`
     - `age >= 18`
   - If the conditions are not met, return:
     - `"Salary cannot be negative."` if `salary < 0`
     - `"Employee age must be 18 or older."` if `age < 18`

### Task 4 [2p]
1. For the `Manager` and `Developer` classes:
   - Add a private field to represent:
     - Number of employees for `Manager`
     - Number of projects for `Developer`
   - Add getters, setters, and constructors for these fields.
   - Ensure the constructors call the superclass (`Employee`) constructor.

2. In the `Employee` class:
   - Add a `showDetails` method that displays `"Employee details: "`.

3. Override `showDetails` in each subclass:
   - **For `Manager`**: Display `"Employee details: Manager of X employees."`
   - **For `Developer`**: Display `"Employee details: Developer with Y projects."`

### Task 5 [2p]
1. Override the `validateEmployee` method in each subclass:
   - **For `Manager`**: Verify that the number of employees is greater than 1. Return `"Number of employees managed must be 1 or greater."` if not.
   - **For `Developer`**: Verify that the number of projects is greater than 1. Return `"Number of projects must be 1 or greater."` if not.

### Task 6 [2p]
1. Overload the `calculateBonus` method in each subclass to accept an `int` parameter representing the bonus per employee/project.
   - **For `Manager`**: Calculate the bonus as `salary * 0.2 + bonus * number of employees`.
   - **For `Developer`**: Calculate the bonus as `salary * 0.15 + bonus * number of projects`.

### Task 7 [1p]
1. In the `Employee` class:
   - Add the `compareSalary` method that takes an `Employee` object as a parameter and returns an `int`:
     - `1` if the current object’s salary is greater than the provided object’s salary.
     - `0` if the salaries are equal.
     - `-1` if the current object’s salary is less than the provided object’s salary.

---

## Implementation Tips

- Use `super` to call constructors in the base class.
- Override methods in subclasses by matching method signatures exactly.
- Implement validation checks with `if` statements, returning appropriate messages.
- Use getters and setters to access and modify private fields.

## Expected Output

Correct implementation should produce:
- Properly initialized objects with accurate constructors and field values.
- Detailed output using `toString` for each class.
- Accurate bonus calculations and validation responses.
- A functional `compareSalary` method for comparing salaries between employees.

---

## Scoring

The assignment is graded out of 10 points, with each task contributing as specified in its description. Complete all tasks to achieve full marks. 

---

## Author: [Your Name]

