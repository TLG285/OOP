
# Problem-LAB02-POO

## Task 1 [3p]
Create a `Complex` class that has two private members of type `int` (real and imaginary). Implement the following:

1. **Constructors**:
   - **First Constructor**: Accepts two parameters of type `int` (the first denotes the real part of a complex number, the second the imaginary part).
   - **Second Constructor**: Does not accept any parameters and calls the first constructor with values `0` and `0`.
   - **Third Constructor**: Copy constructor that accepts a `Complex` object as a parameter and copies it to the `this` object.

2. **Getters and Setters**:
   - Implement getter and setter methods for accessing the private members of the class.

3. **Method `addWithComplex()`**:
   - A `void` method that accepts a `Complex` object as a parameter and adds the provided complex number to the one that calls the function (`this`).

4. **Method `showNumber()`**:
   - A `void` method to display the complex number in the following format:
     - `"a + i * b"` if `b > 0`
     - `"a - i * b"` if `b < 0`
     - `"a"` if `b = 0`

---

## Task 2 [2p]
In the `Student` and `Main` classes, correct two reference-related errors. Your goal is to fix these issues so that the code exhibits the desired behavior (comments in the code indicate how it should behave).

---

## Task 3 [3p]
Implement a `Point` class that contains:

1. **Constructor**:
   - Accepts two real numbers (of type `float`) representing the coordinates.

2. **Method `changeCoords()`**:
   - Accepts two real numbers and modifies the two coordinates of the point.

3. **Method for Displaying the Point**:
   - Displays the point in the format `(x, y)`. Alternatively, you can override `toString()`.

### `Polygon` Class
Implement a `Polygon` class with the following:

1. **Constructor**:
   - Accepts a single number `n` (representing the number of corners of the polygon) and allocates space for points (a point representing an instance of the `Point` class).

2. **Constructor with Coordinates**:
   - Accepts a vector with `2N` real numbers, representing `N` pairs of points that define the corners of a polygon. This constructor calls the constructor mentioned above and fills the point vector with `n` instances of the `Point` class obtained from the provided parameters.

3. **Method for Displaying the Polygon**:
   - Displays all the points of the polygon in a single line. Alternatively, you can override `toString()` (e.g., `"[(1.0, 2.0), (3.0, 4.0), (5.0, 6.0), (7.0, 8.0), (9.0, 10.0)]"`).

---

## Task 4 [2p]
Create a `ContBancar` class with the following fields:

1. **Attributes**:
   - Name of the account holder
   - Balance of the account
   - Annual interest rate (initialized to `0`)

   > **Hint**: Each account holder has the same interest rate.

2. **Constructor**:
   - Accepts parameters for the account holder's name and balance.

3. **Method `depositSold(int suma)`**:
   - Adds the specified amount to the current balance.

4. **Method `extractSold(int suma)`**:
   - Deducts the specified amount from the current balance.

5. **Method `setDobandaAnuala(double nouaDobanda)`**:
   - Sets the new interest rate determined by the bank (the annual interest field represents a percentage).
   > **Hint**: Pay attention to how you declare the interest field, as the annual interest is common for all account holders.

6. **Method `calculateDobanda()`**:
   - Returns the individual annual interest calculated based on the formula: 
   \[
   \text{dobandaAnualaIndivid} = \frac{\text{sold} \times \text{procentDobandaAnuala}}{100}
   \]

7. **Method `toString()`**:
   - Overrides the method to display the account information in the format:
   ```
   Titular [NUME] are in cont [SUMA] RON si o dobanda de [dobanda].
   ```

---
