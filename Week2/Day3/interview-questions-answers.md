# Week 2 Day 3: OOP Interview Answers

Concise answers follow the sections and numbering in `interview-questions.md`.

## OOP Concepts

1. Encapsulation bundles state and behavior while controlling access; for example, a `BankAccount` keeps `balance` private and exposes validated `deposit` and `withdraw` methods.
2. Abstraction exposes essential operations while hiding implementation details, such as a `List` interface hiding its storage structure.
3. Inheritance lets a subtype reuse and specialize a base type's behavior; use it when the subtype truly is an instance of the base type.
4. Polymorphism lets one interface or parent reference represent different concrete behaviors; Java has compile-time overloading and runtime overriding.
5. A `Shape` reference can call `draw()` on a `Circle` or `Square`; a `PaymentMethod` reference can invoke `pay()` on a `CardPayment` or `WalletPayment`.

## Inheritance

1. Inheritance creates a subclass from a superclass with `extends`, allowing it to reuse accessible behavior and specialize it.
2. It supports code reuse and subtype polymorphism when there is a sound IS-A relationship.
3. Java classes support single, multilevel, and hierarchical inheritance; multiple type inheritance is available through interfaces.
4. No; a class can extend only one class, which avoids ambiguous inherited implementations such as the classic diamond conflict.
5. `extends` derives a class from one class or an interface from interfaces; `implements` makes a class satisfy one or more interfaces.
6. IS-A is subtype inheritance (`Car` is a `Vehicle`); HAS-A is composition or association (`Car` has an `Engine`).
7. No; a Java class may directly extend only one class.
8. Yes; for example, `class Car extends Vehicle implements Insurable, Trackable`.
9. No; constructors are not inherited, though a subclass constructor can call a superclass constructor with `super(...)`.
10. Private fields are part of the superclass object but cannot be accessed directly by subclasses; accessible superclass methods can expose controlled access.
11. No; a same-signature static method in a subclass hides the superclass method rather than overriding it.
12. Multilevel inheritance is a chain, such as `Vehicle -> Car -> ElectricCar`.
13. Hierarchical inheritance has multiple subclasses extending one superclass, such as `Car` and `Bike` extending `Vehicle`.
14. The diamond problem is ambiguity when a type inherits the same implementation along multiple paths; Java disallows multiple class inheritance and requires resolving conflicting interface defaults.
15. The child field hides the parent field; the reference's declared type determines which field access is selected, and `super.name` accesses the parent field.
16. Yes; it may add abstract or concrete methods and can defer implementation to a concrete descendant.
17. No; a `final` class cannot be subclassed.
18. `Object` is the superclass at the root of every Java class hierarchy (except `Object` itself), providing common methods such as `equals`, `hashCode`, and `toString`.

## Polymorphism

1. Polymorphism allows the same operation or reference type to work with different concrete forms.
2. The usual categories are compile-time polymorphism (overloading) and runtime polymorphism (overriding).
3. Compile-time polymorphism selects an overloaded method from the method name and compile-time argument types.
4. Runtime polymorphism selects an overridden instance method using the actual object's class.
5. Overloading uses the same method name with different parameter lists; overriding replaces an inherited instance method with a compatible implementation.
6. Java uses superclass or interface references and dynamic dispatch to invoke an object's overriding method.
7. Dynamic method dispatch is the JVM's runtime selection of the most specific overridden instance method for the receiver object.
8. Yes; interfaces and lambdas can provide polymorphic behavior without a concrete class inheritance relationship between implementations.
9. No; constructors are not inherited or overridden, although they can be overloaded.
10. No; static methods are resolved by the declared type and can be hidden, not dynamically dispatched.
11. Early binding is resolved at compile time; late binding resolves an overridden instance method at runtime.
12. The reference exposes members available on the parent type, while overridden instance-method calls execute the child's implementation.
13. Not directly; cast to the child type after checking with `instanceof`, or declare the method on the common parent/interface.
14. Upcasting treats a child object as a parent and is generally implicit; downcasting converts a parent reference to a child type and must be valid at runtime.
15. The JVM dispatches an overridden instance call based on the runtime class of the receiver.

## Method Overriding

1. Overriding provides a subclass implementation for an inherited, non-private instance method with the same signature.
2. The method must be inherited and have the same signature; its return must be same or covariant, visibility cannot narrow, and checked exceptions cannot broaden.
3. No; private methods are not inherited, so a same-named child method is a separate method.
4. No; a subclass static method hides the superclass static method.
5. No; a `final` method cannot be overridden.
6. Yes, if the new return type is identical or covariant for reference types; primitive return types must match exactly.
7. A covariant return type is a more specific reference type returned by an overriding method.
8. No; an overriding method must be at least as accessible as the inherited method.
9. Yes; for example, a protected method may be overridden as public.
10. It may declare fewer or narrower checked exceptions, or unchecked exceptions; it cannot add a broader checked exception.
11. No, but `@Override` is recommended because the compiler catches signature mistakes.
12. No; overriding requires an inheritance or interface-implementation relationship.
13. The child inherits the concrete parent implementation, and runtime dispatch uses it unless another descendant overrides it.
14. Yes; `super.method()` invokes the immediate superclass implementation.
15. Overriding is runtime-dispatched for instance methods; hiding applies to static methods and is selected by the reference/class type.

## `super` Keyword

1. `super` refers to the current object's superclass part.
2. It calls a superclass constructor or accesses an accessible superclass member hidden or overridden by the child.
3. `this` refers to the current object; `super` selects the superclass implementation or constructor.
4. Use `super.fieldName` when the parent field is accessible.
5. Use `super.methodName(arguments)` to call the superclass implementation.
6. Use `super(arguments)` as the first constructor statement to choose a superclass constructor.
7. No; a constructor can use either `this(...)` or `super(...)` as its first explicit constructor invocation, not both.
8. An explicit `super(...)` must be first; if omitted, Java inserts `super()` when the parent has an accessible no-argument constructor.
10. No; `super` needs an instance context and cannot be used in a static method.
11. Yes; `super.method()` explicitly invokes the overridden parent implementation.
12. No; private parent members are not directly accessible with `super`; use an accessible parent method if provided.

## Abstract Classes

1. An abstract class is a class declared with `abstract`; it may contain abstract methods and cannot be instantiated directly.
2. It provides shared state or implementation while requiring concrete subclasses to implement selected behavior.
3. No, but a reference variable of its type can refer to a concrete subclass object.
4. Yes; constructors initialize the superclass portion when a subclass is created.
5. Yes; it can contain concrete instance and static methods.
6. Yes; it can be abstract to prevent direct instantiation or to serve as an extensible base.
7. Yes; static methods belong to the class and can have bodies.
8. Yes; a final concrete method cannot be overridden.
9. Yes; it can declare `public static void main(String[] args)` and be used as an entry point.
10. Yes; an abstract class may extend another abstract class.
11. Yes; it may implement an interface and leave some methods for a concrete subclass.
12. The child must also be abstract, or compilation fails until it implements all inherited abstract methods.
13. No; an abstract method must be overridable, while a private method is not inherited.
14. No; an abstract method cannot be static or final because it must be implemented by a subclass.
15. Yes; the reference can point to an instance of a concrete subclass.
16. Yes; it can have instance fields, constructors, and other class members.
17. An abstract class cannot be directly instantiated and may contain unimplemented methods; a concrete class must implement all inherited abstract methods.
18. No; `abstract` requires extension for implementation while `final` forbids subclassing.

## Interfaces

1. An interface defines a contract of methods and constants that implementing classes provide or inherit.
2. Interfaces support abstraction, loose coupling, and multiple type inheritance.
3. Declare it with `interface`, for example `interface Payable { void pay(); }`.
4. No; instantiate a class or use an implementing object, including a lambda for a functional interface.
5. Yes; interface fields are constants.
6. Interface fields are implicitly `public static final`.
7. No; interfaces cannot be instantiated and have no constructors.
8. Yes; ordinary abstract interface methods are implicitly public and abstract.
9. Yes; a `default` method can provide an instance implementation.
10. Yes; a static interface method has a body and is called through the interface name.
11. Yes; since Java 9, private methods may support code reuse inside interface default or static methods.
12. Yes; a class can implement multiple interfaces.
13. Yes; an interface can extend another interface.
14. Yes; an interface can extend several interfaces.
15. No; interfaces extend interfaces, while classes implement interfaces.
16. A functional interface has exactly one abstract method, though it may have default, static, and Object-compatible methods.
17. `@FunctionalInterface` asks the compiler to verify that the interface remains functional.
18. An abstract class can hold instance state and constructors and has single class inheritance; an interface defines a type contract and supports multiple implementation.
19. A class must resolve a conflict between unrelated default methods by overriding the method and may explicitly call `InterfaceName.super.method()`.
20. Yes; an interface can declare a static `main` method.

## Scanner Class

1. `Scanner` parses primitive values and tokens from input sources such as the keyboard, a string, or a file.
2. It is in `java.util`.
3. For keyboard input, use `Scanner input = new Scanner(System.in);` after importing `java.util.Scanner`.
4. `next()` reads one token up to whitespace; `nextLine()` reads the remainder of the current line.
5. `nextInt()` parses an integer token; `nextDouble()` parses a floating-point token.
6. `nextInt()` throws `InputMismatchException` and leaves the invalid token unread.
7. `InputMismatchException` is an unchecked exception raised when the next token does not match the requested type.
8. `nextInt()` leaves the line terminator behind; consume it with `nextLine()` before reading the next full line.
9. Read a one-character token with `next().charAt(0)` after ensuring the token is nonempty.
10. Use `nextBoolean()` for `true` or `false`; invalid text causes `InputMismatchException`.
11. `hasNext()` checks whether another token is available without consuming it.
12. `hasNextInt()` checks whether the next token can be parsed as an integer; `nextInt()` reads it or throws an exception.
13. Close a Scanner to release resources such as an opened file; close wrappers when finished.
14. Closing a Scanner over `System.in` closes the underlying standard input stream, so later keyboard reads may fail.
15. Avoid multiple Scanners on `System.in`; they can buffer input from each other and closing one closes the shared stream.

## Constructors and Constructor Chaining

1. A constructor initializes a new object; its name matches the class and it has no return type.
2. A constructor initializes an object and is not inherited or overridden; a method performs behavior, has a return type, and can be called later.
3. Constructors are either compiler-provided default constructors or programmer-declared no-argument/parameterized constructors; they can be overloaded.
4. The default constructor is the no-argument constructor inserted by the compiler only when the class declares no constructor.
5. A parameterized constructor accepts arguments to initialize fields or validate the object.
6. Yes; constructors can have different parameter lists.
7. No; constructors are not inherited, so they cannot be overridden.
8. Yes; private constructors restrict construction, often for utility classes, factories, or singletons.
9. No; constructors cannot be static because they initialize instances.
10. Constructor chaining is one constructor delegating to another in the same class with `this(...)` or a parent constructor with `super(...)`.
11. `this(...)` calls another constructor in the same class; `super(...)` calls a constructor in the immediate superclass.
12. The child must explicitly call a matching accessible parent constructor with `super(arguments)` or compilation fails.
13. Yes; use `this(...)` as the first statement, and the target constructor performs the initialization.
14. The superclass constructor runs first, then subclass instance initialization and its constructor body; the chain continues from the root down.
15. Java requires the superclass or same-class initialization chain to run before the constructor body uses the object.

## Access and Non-Access Modifiers

1. Access modifiers control which code can access classes, constructors, methods, and fields.
2. `public` is broadly accessible; `private` is class-only; `protected` allows same-package access and subclass access; package-private (no keyword) is package-only.
3. No; a top-level class can only be public or package-private.
4. No; `protected` is not allowed on a top-level class.
5. Access modifiers set visibility; non-access modifiers describe other behavior, such as `static`, `final`, or `abstract`.
6. `static` makes a field or method belong to the class rather than an individual instance.
7. `final` prevents reassignment of a variable, overriding of a method, or subclassing of a class.
8. `abstract` marks a class as non-instantiable directly or a method as requiring implementation by a concrete subclass.
9. Yes; a final variable can be assigned once, either at declaration, in an initializer, or in a constructor as permitted for the variable kind.
10. Yes; a final method cannot be overridden.
11. Yes; a final class cannot be subclassed.
12. `finalize()` was a deprecated, unreliable cleanup hook and is being removed; `final` is a keyword for restricting reassignment, overriding, or inheritance.
