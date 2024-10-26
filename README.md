
---
# Problem-LAB03-POO

## Task 1 [1p]
Design a `Form` class that will have the private field `color` (String).

### Requirements:
- A constructor without parameters that initializes the color to “white”.
- A parameterized constructor.
- A method `float getArea()` that returns the value `0`.
- A method `toString()` that returns: 
  ```
  This form has the color [color]
  ```

---

## Task 2 [2p]
Derive the classes `Square`, `Triangle`, and `Circle` from the `Form` class:

### Class Specifications:
- **Triangle** (isosceles triangle) will have two members: `height` and `base` (adjacent to the congruent angles), both of type `float`.
- **Circle** will have a member `radius` of type `float`.
- **Square** will have a member `side` of type `float`.

### Requirements for Derived Classes:
- Implement constructors without parameters.
- Implement constructors that allow for member initialization. Identify a way to reuse existing code.
- Override the method `getArea()` to return the area specific to each geometric figure.
- Override the method `toString()` in the derived classes to utilize the implementation from the base class.

---

## Task 3 [2p]
Add an `equals()` method in the `Triangle` class.

### Justification:
- Justify the equivalence criteria you choose. 
- Hint: You can automatically generate this method using your IDE. Select the fields that you consider significant and analyze how the `equals` method will be overridden.

---

## Task 4 - Upcasting [1p]
Create an array of `Form` objects and populate it with `Triangle`, `Circle`, and `Square` objects (upcasting). Traverse this array and call the `toString()` method for its elements. 

### Observations:
- Note the behavior you observe when calling `toString()` for each element in the array.

---

## Task 5 - Downcasting [2p]
Add the following methods to the respective classes:

- **Triangle**: `printTriangleDimensions()`
- **Circle**: `printCircleDimensions()`
- **Square**: `printSquareDimensions()`

### Implementation:
- These methods should display the base and height for triangles, the radius for circles, and the side length for squares.

### Instructions:
- Traverse the vector created in the previous exercise. Using downcasting to the corresponding class, call the specific methods:
  - `printTriangleDimensions` for `Triangle`
  - `printCircleDimensions` for `Circle`
  - `printSquareDimensions` for `Square`

### Type Checking:
- Use the `instanceof` operator to determine the type of the current object.

---

## Task 6 - Aggregation [1p]
Display the dimensions of the forms in the array created without using the `instanceof` operator.

---

## Task 7 - Final [1p]
Display the perimeter of each object in the created array using only the `printPerimeter` function. Modify only the contents of the function while keeping the header identical.

---
