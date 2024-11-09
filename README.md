Here's a simple `README.md` file that explains the requirements for each task in the lab exercise and provides guidance for completing them:

---

# Laboratory 05 - OOP (Object-Oriented Programming)

## Overview
In this lab, you will implement a series of classes and interfaces to practice working with object-oriented principles such as inheritance, interfaces, and polymorphism in Java. Each task builds upon your understanding of Java interfaces, abstract classes, and custom class implementations.

---

### Task 1 - Implementing Task Interface
Create three implementations of the `Task` interface with different behaviors:

1. **OutTask**: Displays a specific message. The message is passed through the class constructor.
2. **RandomOutTask**: Generates and displays a random integer message using a globally initialized `Random` instance (seeded with `12345`). The random number should be generated in the constructor.
3. **CounterOutTask**: Increments and displays a global counter with each instance of this class.

#### Files Required
- `Task.java` (interface with method definitions)
- `OutTask.java`
- `RandomOutTask.java`
- `CounterOutTask.java`

---

### Task 2 - Implementing Container Interface
Define the `Container` interface, which will handle collections of `Task` objects. The interface should include the following methods:

- `pop()`: Retrieves and removes the next task.
- `push(Task)`: Adds a task to the container.
- `size()`: Returns the number of tasks in the container.
- `isEmpty()`: Checks if the container is empty.
- `transferFrom(Container)`: Transfers all tasks from another container to the current container.

Then, implement two classes based on different data storage strategies:

1. **Stack**: Implements a Last-In-First-Out (LIFO) strategy.
2. **Queue**: Implements a First-In-First-Out (FIFO) strategy.

#### Files Required
- `Container.java` (interface with method definitions)
- `Stack.java`
- `Queue.java`

---

### Task 3 - Implementing Arithmetic Interfaces
Define four interfaces for basic arithmetic operations:

- **Minus**: Declares a `minus(float value)` method.
- **Plus**: Declares a `plus(float value)` method.
- **Mult**: Declares a `mult(float value)` method.
- **Div**: Declares a `div(float value)` method.

Create an `Operation` class that implements all four interfaces. This class should:
- Have a `number` field (of type `float`) that stores the current value.
- Implement each arithmetic method, performing operations on `number`.
- Include a `getNumber()` method that returns the current value of `number`.
- Display an error message if a division by zero is attempted without performing the operation.

#### Files Required
- `Minus.java`, `Plus.java`, `Mult.java`, `Div.java` (each defining one method)
- `Operation.java`

---

### Task 4 - Song and Album Classes
Define the `Song` and `Album` classes, along with specific album types:

1. **Song Class**:
   - Stores `name` (String), `id` (int), and `composer` (String).
   - Has a constructor to initialize these attributes.
   - Includes getter and setter methods for each attribute.
   - Overrides `toString()` to return a string in the format: `Song{name=name, id=id, composer=composer}`.

2. **Album Class**:
   - Stores a list of `Song` objects.
   - Declares an abstract method `addSong(Song)` for adding a song.
   - Implements `removeSong(Song)` to remove a song from the list.
   - Overrides `toString()` to return a string in the format: `Album{songs=[Song, Song, ...]}`.

3. **Album Subclasses**:
   Implement `addSong(Song song)` in each subclass according to specific rules:
   - **DangerousAlbum**: Accepts only songs with prime-number IDs.
   - **ThrillerAlbum**: Accepts only songs by "Michael Jackson" with even-numbered IDs.
   - **BadAlbum**: Accepts only songs with three-letter names and palindromic IDs.
   
   If a song doesn't meet the criteria, it will not be added to the album.

#### Files Required
- `Song.java`
- `Album.java`
- `DangerousAlbum.java`
- `ThrillerAlbum.java`
- `BadAlbum.java`

---

### Summary
This lab covers fundamental concepts of object-oriented design and will help solidify your understanding of interfaces, abstract classes, inheritance, and custom data structures. Each task demonstrates a different aspect of OOP principles in Java. Ensure to test each class thoroughly to confirm adherence to the requirements.

---
