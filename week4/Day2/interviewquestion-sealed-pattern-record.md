1. Sealed Classes – Interview Questions with Answers
Q1. What is a class in Java?
Answer:

A class is a blueprint or template used to create objects. It contains variables and methods.

Example:
class Employee {

    int id;
    String name;

    void display() {
        System.out.println(id + " " + name);
    }
}


Q2. What is inheritance in Java?
Answer:

Inheritance is a mechanism in Java where one class acquires the properties and methods of another class.

We use the extends keyword to implement inheritance.
class Animal {
    void eat() {
        System.out.println("Animal is eating");
    }
}

class Dog extends Animal {
    void bark() {
        System.out.println("Dog is barking");
    }
}


Q3. What is a sealed class in Java?
Answer:

A sealed class is a class that restricts which other classes can inherit from it.

In normal inheritance, any accessible class can extend a non-final class. A sealed class allows us to specify exactly which classes are permitted to extend it.

Example:
sealed class Vehicle permits Car, Bike {
}

final class Car extends Vehicle {
}

final class Bike extends Vehicle {
}


Here:
- Vehicle is a sealed class.
- Car and Bike are permitted subclasses.
- Other classes cannot directly extend Vehicle.
Q4. Why do we use sealed classes?
Answer:

Sealed classes are used to control inheritance.

Advantages:
1. Restrict unwanted inheritance.
2. Improve application design.
3. Control class hierarchies.
4. Make code easier to maintain.
5. Provide better control over application architecture.
Q5. In which Java version were sealed classes introduced?
Answer:

Sealed classes were introduced as a preview feature in Java 15.

They became a permanent feature in Java 17.
Q6. What is the purpose of the sealed keyword?
Answer:

The sealed keyword is used to restrict which classes can extend a particular class or implement a particular interface.

Example:
sealed class Shape permits Circle, Square {
}


Only Circle and Square are permitted to directly extend Shape.
Q7. What is the purpose of the permits keyword?
Answer:

The permits keyword specifies which classes are allowed to extend a sealed class or implement a sealed interface.

Example:
sealed class Payment permits CreditCard, UPI {
}

final class CreditCard extends Payment {
}

final class UPI extends Payment {
}


Q8. What are the three keywords used with sealed classes?
Answer:

Java provides three important keywords:
1. sealed – Restricts inheritance.
2. final – Prevents further inheritance.
3. non-sealed – Allows unrestricted inheritance from that subclass.
Example:
sealed class Animal permits Dog, Cat {
}

final class Dog extends Animal {
}

non-sealed class Cat extends Animal {
}

class PersianCat extends Cat {
}


Q9. What is the difference between sealed, final, and non-sealed?
Answer:
Keyword	Meaning
sealed	Restricts which classes can extend it
final	Does not allow inheritance
non-sealed	Allows unrestricted inheritance

Q10. Can an interface be sealed?
Answer:

Yes. Java allows sealed interfaces.

Example:
sealed interface Payment permits Cash, Card {
}

final class Cash implements Payment {
}

final class Card implements Payment {
}


Q11. Can a sealed class have constructors and methods?
Answer:

Yes. A sealed class can have constructors, variables, and methods just like a normal class.

Example:
sealed class Employee permits Manager {

    int id;

    Employee(int id) {
        this.id = id;
    }

    void display() {
        System.out.println(id);
    }
}

final class Manager extends Employee {

    Manager(int id) {
        super(id);
    }
}


Q12. Can we create an object of a sealed class?
Answer:

Yes, provided it is not an abstract class.

Example:
sealed class Vehicle permits Car {
}

final class Car extends Vehicle {
}

public class Main {
    public static void main(String[] args) {

        Vehicle v = new Vehicle();
        Car c = new Car();
    }
}


Q13. What happens if a permitted subclass does not use final, sealed, or non-sealed?
Answer:

The compiler generates an error.

Every direct subclass of a sealed class must declare one of these three modifiers:
- final
- sealed
- non-sealed
Q14. Can a final class be extended?
Answer:

No. A final class cannot be inherited by another class.

Example:
final class Employee {
}

// Compilation error
// class Manager extends Employee { }


Q15. Can a non-sealed class be extended?
Answer:

Yes. A non-sealed class allows normal inheritance.

Example:
sealed class Animal permits Dog {
}

non-sealed class Dog extends Animal {
}

class Puppy extends Dog {
}



2. Pattern Matching – Interview Questions with Answers
Q16. What is pattern matching in Java?
Answer:

Pattern matching is a feature that simplifies checking the type of an object and converting it into that type.

It reduces unnecessary typecasting and makes code easier to read.
Q17. What is the instanceof operator?
Answer:

The instanceof operator checks whether an object belongs to a particular class or its subclass.

Example:
public class Main {

    public static void main(String[] args) {

        Object obj = "Hello";

        if (obj instanceof String) {
            System.out.println("Object is a String");
        }
    }
}


Output:
Object is a String


Q18. How was instanceof used before pattern matching?
Answer:

Earlier, we had to check the object's type and then explicitly typecast it.

Example:
Object obj = "Hello Java";

if (obj instanceof String) {

    String str = (String) obj;

    System.out.println(str.length());
}


Here, we perform two operations:
1. Check the object type.
2. Convert the object into String.
Q19. What is pattern matching with instanceof?
Answer:

Pattern matching allows us to check the object type and declare a variable of that type in a single statement.

Example:
Object obj = "Hello Java";

if (obj instanceof String str) {

    System.out.println(str.length());
}


Here:
- obj is the original object.
- String is the type being checked.
- str is the pattern variable.
- Java automatically makes the variable available when the check succeeds.
Q20. What is the difference between traditional instanceof and pattern matching?
Answer:

Traditional approach:
Object obj = "Java";

if (obj instanceof String) {

    String str = (String) obj;

    System.out.println(str);
}


Pattern matching approach:
Object obj = "Java";

if (obj instanceof String str) {

    System.out.println(str);
}


Traditional	Pattern Matching
Requires explicit typecasting	No explicit typecasting
More lines of code	Less code
Less readable	More readable
Type checking and casting separately	Type checking and variable declaration together

Q21. Can pattern matching reduce typecasting?
Answer:

Yes. Pattern matching automatically handles the type conversion after successfully checking the object type.

This reduces explicit typecasting.
Q22. What is a pattern variable?
Answer:

A pattern variable is a variable declared as part of a pattern matching expression.

Example:
Object obj = "Welcome";

if (obj instanceof String str) {
    System.out.println(str.toUpperCase());
}


Here, str is the pattern variable.
Q23. What is the scope of a pattern variable?
Answer:

A pattern variable is available only in the scope where Java can guarantee that the type check has succeeded.

Example:
Object obj = "Java";

if (obj instanceof String str) {
    System.out.println(str);
}

// str cannot be accessed here


Q24. Can we use pattern matching with user-defined classes?
Answer:

Yes. Pattern matching works with user-defined classes.

Example:
class Employee {
    void work() {
        System.out.println("Employee is working");
    }
}

public class Main {

    public static void main(String[] args) {

        Object obj = new Employee();

        if (obj instanceof Employee emp) {
            emp.work();
        }
    }
}


Q25. In which Java version was pattern matching for instanceof introduced?
Answer:

Pattern matching for instanceof was introduced as a preview feature in Java 14 and became a permanent feature in Java 16.
Q26. Can we use pattern matching with String?
Answer:

Yes.

Example:
Object obj = "Hello Java";

if (obj instanceof String str) {
    System.out.println("Length: " + str.length());
}


Q27. Can we use pattern matching with inheritance?
Answer:

Yes. Pattern matching supports class inheritance.

Example:
class Animal {
}

class Dog extends Animal {
    void bark() {
        System.out.println("Dog barking");
    }
}

public class Main {

    public static void main(String[] args) {

        Animal animal = new Dog();

        if (animal instanceof Dog dog) {
            dog.bark();
        }
    }
}


Q28. What are the advantages of pattern matching?
Answer:
1. Reduces typecasting.
2. Reduces duplicate code.
3. Improves readability.
4. Makes code easier to maintain.
5. Reduces the chances of typecasting errors.
Q29. What happens if the instanceof condition is false?
Answer:

The block inside the if statement will not execute.

Example:
Object obj = 100;

if (obj instanceof String str) {
    System.out.println(str);
} else {
    System.out.println("Object is not String");
}


Output:
Object is not String


Q30. Is pattern matching available only for instanceof?
Answer:

No. Java has introduced pattern matching in other areas too.

For example:
- Pattern matching for instanceof (Java 16).
- Pattern matching for switch (permanent in Java 21).
- Record patterns (permanent in Java 21).

3. Records – Interview Questions with Answers
Q31. What is a record in Java?
Answer:

A record is a special type of class introduced to store data.

It reduces boilerplate code because Java automatically generates commonly required methods such as:
- Constructor
- Accessor methods
- equals()
- hashCode()
- toString()
Example:
record Employee(int id, String name) {
}


Q32. Why do we use records?
Answer:

We use records when we want to create classes mainly for storing data.

Advantages:
1. Less code.
2. Automatically generated constructor.
3. Automatically generated accessor methods.
4. Automatically generated equals() and hashCode().
5. Automatically generated toString().
Q33. In which Java version were records introduced?
Answer:

Records were introduced as a preview feature in Java 14 and became a permanent feature in Java 16.
Q34. What is the difference between a normal class and a record?
Answer:

Normal class:
class Employee {

    private int id;
    private String name;

    Employee(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}


Record:
record Employee(int id, String name) {
}


Normal Class	Record
More code	Less code
Constructor written manually	Constructor generated automatically
Getters written manually	Accessor methods generated automatically
Can have mutable instance fields	Record components are final
Can extend another class	Cannot extend another class

Q35. How do we declare a record?
Answer:

We use the record keyword.

Syntax:
record RecordName(dataType variable1, dataType variable2) {
}


Example:
record Student(int id, String name, double marks) {
}


Q36. Can a record have instance variables?
Answer:

A record cannot declare additional instance fields beyond its record components.

Example:
record Student(int id, String name) {
}


Here, id and name are record components and represent final instance fields.
Q37. Are record fields final?
Answer:

Yes. All record component fields are implicitly final.

Once values are assigned during object creation, they cannot be reassigned.
Q38. Can we create a constructor in a record?
Answer:

Yes. We can create a constructor in a record.

Example:
record Employee(int id, String name) {

    Employee(int id, String name) {
        this.id = id;
        this.name = name;
    }
}


This is a canonical constructor.
Q39. Can a record have methods?
Answer:

Yes. Records can have instance methods and static methods.

Example:
record Employee(int id, String name) {

    void display() {
        System.out.println(id + " " + name);
    }
}


Q40. Can a record extend another class?
Answer:

No. A record cannot extend another class because every record implicitly extends the java.lang.Record class.

However, a record can implement an interface.
Q41. Can a record implement an interface?
Answer:

Yes.

Example:
interface Printable {
    void print();
}

record Employee(int id, String name)
        implements Printable {

    public void print() {
        System.out.println(id + " " + name);
    }
}


Q42. Can we create objects of a record?
Answer:

Yes. We can create record objects using the new keyword.

Example:
record Student(int id, String name) {
}

public class Main {

    public static void main(String[] args) {

        Student s1 = new Student(101, "John");

        System.out.println(s1);
    }
}


Q43. How do we access record values?
Answer:

We access record components using automatically generated accessor methods.

Example:
record Employee(int id, String name) {
}

public class Main {

    public static void main(String[] args) {

        Employee emp = new Employee(101, "David");

        System.out.println(emp.id());
        System.out.println(emp.name());
    }
}


Output:
101
David


Note: Record accessors are named after the components, not using the traditional getId() naming convention.
Q44. What is the purpose of equals(), hashCode(), and toString() in records?
Answer:

Java automatically generates these methods.
- equals() – Compares record component values.
- hashCode() – Generates a hash code based on component values.
- toString() – Returns a readable representation of the record.
Example:
record Employee(int id, String name) {
}

public class Main {

    public static void main(String[] args) {

        Employee e1 = new Employee(101, "John");
        Employee e2 = new Employee(101, "John");

        System.out.println(e1.equals(e2));
        System.out.println(e1);
    }
}


Output:
true
Employee[id=101, name=John]


Q45. Can we modify record values after object creation?
Answer:

No. Record component fields are final.

Example:
record Employee(int id, String name) {
}

public class Main {

    public static void main(String[] args) {

        Employee emp = new Employee(101, "John");

        // Compilation error
        // emp.id = 102;
    }
}


Q46. What is a compact constructor in a record?
Answer:

A compact constructor is a special constructor used to validate record component values without explicitly declaring constructor parameters or assigning fields.

Example:
record Employee(int id, String name) {

    Employee {
        if (id <= 0) {
            throw new IllegalArgumentException(
                "Invalid Employee ID"
            );
        }

        if (name == null) {
            throw new IllegalArgumentException(
                "Name cannot be null"
            );
        }
    }
}


Q47. Can records have static variables and methods?
Answer:

Yes. Records can contain static variables and static methods.

Example:
record Employee(int id, String name) {

    static String company = "ABC Technologies";

    static void displayCompany() {
        System.out.println(company);
    }
}


Q48. Can we create a record inside another class?
Answer:

Yes. We can declare a record inside another class.

Example:
class Department {

    record Employee(int id, String name) {
    }
}


Q49. Are records suitable for DTOs?
Answer:

Yes. Records are very useful for DTOs (Data Transfer Objects).

DTOs are used to transfer data between different layers of an application.

Example:
record EmployeeDTO(
    int id,
    String name,
    String email
) {
}


This is useful in Spring Boot REST APIs when we want a simple data-carrying object.
Q50. Are records completely immutable?
Answer:

Records are shallowly immutable.

Their component fields cannot be reassigned, but if a component refers to a mutable object such as a List, that object's contents may still change.

Example:
import java.util.List;

record Student(int id, List<String> subjects) {
}


The subjects reference cannot be reassigned, but its underlying List can still be modified.

4. Important Comparison Questions
Q51. What is the difference between a normal class and a sealed class?
Normal Class	Sealed Class
Inheritance is generally unrestricted	Inheritance is restricted
No permits clause required	Permitted subclasses are specified
Uses normal class declaration	Uses sealed keyword

Q52. What is the difference between final and sealed classes?
Final Class	Sealed Class
Cannot be extended	Can be extended by permitted classes
No subclasses	Has a controlled set of subclasses
Uses final keyword	Uses sealed keyword

Q53. What is the difference between a record and a normal Java class?
Answer:

A record is mainly designed to carry data with less boilerplate code, whereas a normal class provides greater flexibility for application logic, state management, and inheritance.
Q54. What is the difference between pattern matching and traditional typecasting?
Answer:

Traditional typecasting requires us to explicitly convert an object into another type.

Pattern matching checks the type and declares a correctly typed variable in one step.
Q55. Which Java 17 features are useful for application development?
Answer:

Three useful features are:
1. Sealed Classes – Control inheritance.
2. Pattern Matching – Simplify type checking.
3. Records – Reduce boilerplate code when creating data classes.

5. Practical Coding Interview Questions with Answers
These are simple programs you can ask students to write during interviews or practical assessments.
Program 1: Demonstrate a sealed class
sealed class Animal permits Dog, Cat {
}

final class Dog extends Animal {
}

final class Cat extends Animal {
}

public class Main {

    public static void main(String[] args) {

        Animal a1 = new Dog();
        Animal a2 = new Cat();

        System.out.println("Sealed class demonstrated");
    }
}


Expected learning: sealed, permits, final.
Program 2: Demonstrate pattern matching
public class PatternDemo {

    public static void main(String[] args) {

        Object obj = "Java Programming";

        if (obj instanceof String str) {

            System.out.println("String: " + str);

            System.out.println(
                "Length: " + str.length()
            );
        }
    }
}


Expected learning: instanceof, pattern variable, type checking.
Program 3: Create an Employee record
record Employee(int id, String name, double salary) {
}

public class Main {

    public static void main(String[] args) {

        Employee emp = new Employee(
            101, "John", 50000
        );

        System.out.println("ID: " + emp.id());
        System.out.println("Name: " + emp.name());
        System.out.println("Salary: " + emp.salary());
    }
}


Expected learning: record declaration, constructor, accessor methods.
Program 4: Record with a method
record Employee(int id, String name, double salary) {

    double calculateAnnualSalary() {
        return salary * 12;
    }
}

public class Main {

    public static void main(String[] args) {

        Employee emp = new Employee(
            101, "John", 50000
        );

        System.out.println(
            emp.calculateAnnualSalary()
        );
    }
}


Expected learning: Defining methods inside records.
Program 5: Record with compact constructor
record Student(int id, String name, int age) {

    Student {
        if (age < 18) {
            throw new IllegalArgumentException(
                "Age must be 18 or above"
            );
        }
    }
}

public class Main {

    public static void main(String[] args) {

        Student s1 = new Student(
            101, "John", 22
        );

        System.out.println(s1);
    }
}


Expected learning: Compact constructor and validatio
