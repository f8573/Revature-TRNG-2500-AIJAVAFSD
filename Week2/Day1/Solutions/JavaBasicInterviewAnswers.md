# Java Basics Interview Answers

1. **JDK vs JRE:** The JDK includes tools for developing Java programs, including the compiler; the JRE provides the runtime needed to run Java programs.
2. **JVM:** The Java Virtual Machine loads and executes bytecode and manages runtime services such as memory and garbage collection.
3. **JVM memory areas:** The main areas are the heap, per-thread Java stacks, method area (commonly implemented as Metaspace), program counters, and native method stacks.
4. **JIT compiler:** A Just-In-Time compiler translates frequently executed bytecode into native machine code while the program runs.
5. **Java platform:** Java programs target the JVM and its libraries, so the same bytecode can run on systems with compatible JVMs.
6. **Write once, run anywhere:** Java source compiles to platform-independent bytecode, and each supported platform supplies a JVM to execute it.
7. **ClassLoader:** A class loader finds and loads class definitions when needed; the standard delegation model asks parent loaders before searching at a lower level.
8. **Is main a keyword?:** No. main is an ordinary method name that the Java launcher recognizes when looking for the application's entry point.
9. **Can the modifiers be public void static?:** No. Method modifiers must precede the return type, so write public static void main(String[] args); modifier order among modifiers can vary.
10. **Default local-variable values:** Local variables have no automatic default value and must be definitely assigned before use.
11. **Running without arguments:** The launcher still calls main; it passes an empty, non-null String array.
12. **Value of the arguments array:** With no command-line arguments, args.length is 0.
13. **byte vs char:** byte is a signed 8-bit integer from -128 to 127; char is an unsigned 16-bit UTF-16 code unit from 0 to 65,535.
14. **Wrapper object to int:** Call intValue(), or assign the wrapper to an int and let Java unbox it.
15. **String vs StringBuffer vs StringBuilder:** String is immutable; StringBuilder is mutable and unsynchronized; StringBuffer is mutable and synchronizes its methods.
16. **String constant pool:** It is the JVM's pool of canonical strings, allowing equal literals to share a pooled instance.
17. **Ways to create Strings:** Commonly, use a literal or construct an object with new String(...); literals use the pool, while new String creates a distinct object.
18. **Why Strings are immutable:** Immutability supports safe sharing, stable hash values, string pooling, and security-sensitive uses such as class names and file paths.
19. **Why main is public:** The launcher must be able to access the entry-point method from outside the application class.
20. **Why make a Hello class public?:** A public top-level class is accessible outside its package and must match the source filename; other top-level classes in that file can be package-private, but not private.
21. **System.out.println:** System is java.lang.System; its static out field is a PrintStream, and println writes the value followed by a line separator.
22. **Default package:** If no package declaration appears, the class belongs to the unnamed package; java.lang is imported automatically, but it is not the default package.
23. **Heap vs stack:** The heap stores objects and arrays; each thread's stack stores method frames, local variables, and intermediate call state.
24. **print vs println:** print writes without ending the line; println writes the value and then a line separator.
25. **Purpose of bytecode:** Bytecode is the JVM instruction format produced by compilation; it can be verified and executed by compatible JVMs.
26. **Java features:** Java is object-oriented, statically typed, portable through bytecode, garbage-collected, supports concurrency, and can use JIT compilation.
27. **== vs equals():** For primitives, == compares values; for references, it compares identity; equals() compares logical equality when the class implements it.
28. **Five String methods:** length() returns the character count; charAt(i) reads a character; substring(a,b) extracts a range; contains(s) checks for a sequence; equals(s) compares content.
29. **Package:** A package groups related types, provides a namespace to avoid naming conflicts, and participates in access control.
30. **Java version for this lab:** The Day 1 lab targets JDK 17; this environment reports OpenJDK 17.0.21.
31. **Compile and run:** Run javac ClassName.java, then java ClassName from the appropriate directory or with the correct classpath.
32. **Wrapper class:** A wrapper represents a primitive value as an object, which is useful with generics and APIs that require references.
33. **String to int:** Use Integer.parseInt("400"), which returns the primitive value 400.
34. **Who calls main?:** The Java launcher starts the JVM, which loads the class and invokes the recognized main entry point.
35. **Why no object is needed for main:** main is static, so it belongs to the class and can be called without creating an instance.
36. **Bytecode:** Bytecode is the platform-independent instruction sequence stored in class files for execution by a JVM.
37. **Source to execution:** Write source code, compile it to class-file bytecode, load and verify the classes in a JVM, then interpret or JIT-compile instructions as they run.
38. **Common Day 1 issue and fix:** Concurrent appends to a shared StringBuilder can lose updates or throw an indexing exception; use StringBuffer or synchronize access when multiple threads mutate the same text.
39. **Value vs reference types:** A primitive variable contains a primitive value; a reference variable contains a reference to an object. Java passes both kinds of arguments by value, copying either the primitive value or the reference.
40. **String str = null:** The variable currently refers to no String object; calling an instance method through it throws NullPointerException.
