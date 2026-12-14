# Java Multithreading – Top Interview Questions and Answers

> **Note:** Diagrams use [Mermaid](https://mermaid.js.org/) syntax. They render automatically on GitHub, GitLab, Obsidian, Typora, Notion, and VS Code (with a Mermaid preview extension).

---

## Table of Contents

- [Section 1: Multithreading Fundamentals](#section-1-multithreading-fundamentals)
- [Section 2: Synchronization and Thread Safety](#section-2-synchronization-and-thread-safety)
- [Section 3: Inter-Thread Communication](#section-3-inter-thread-communication)
- [Section 4: Thread Pools and Advanced Concepts](#section-4-thread-pools-and-advanced-concepts)

---

## Section 1: Multithreading Fundamentals

### 1. What is multithreading in Java?

Multithreading in Java is a feature that allows multiple threads to execute concurrently within a single program.

It helps improve CPU utilization and application responsiveness by allowing multiple tasks to progress concurrently.

```mermaid
flowchart LR
    subgraph P["Java Program (Single Process)"]
        direction TB
        M["main thread"]
        T1["Thread 1: Download file"]
        T2["Thread 2: Render UI"]
        T3["Thread 3: Background sync"]
    end
    M -->|starts| T1
    M -->|starts| T2
    M -->|starts| T3
```

**Examples:**
- Downloading files while browsing a website.
- Processing multiple client requests in a web server.
- Running background tasks while a user interacts with an application.

### 2. What is a thread in Java?

A thread is the smallest unit of execution within a process.

A Java application can have multiple threads executing different tasks concurrently. Every Java application starts with at least one thread, called the `main` thread.

### 3. What are the different ways to create a thread in Java?

There are two traditional ways:

```mermaid
flowchart TD
    A["Create a Thread"] --> B["1. Extend Thread class"]
    A --> C["2. Implement Runnable interface"]
    B --> B1["Override run()"]
    B1 --> B2["new MyThread().start()"]
    C --> C1["Override run()"]
    C1 --> C2["new Thread(task).start()"]
```

**1. Extending the Thread class**

Create a class that extends `Thread` and override its `run()` method.

```java
class MyThread extends Thread {

    @Override
    public void run() {
        System.out.println("Thread is running");
    }
}

public class Main {
    public static void main(String[] args) {
        MyThread t = new MyThread();
        t.start();
    }
}
```

**2. Implementing the Runnable interface**

Create a class that implements `Runnable` and override its `run()` method.

```java
class MyTask implements Runnable {

    @Override
    public void run() {
        System.out.println("Thread is running");
    }
}

public class Main {
    public static void main(String[] args) {
        MyTask task = new MyTask();

        Thread t = new Thread(task);
        t.start();
    }
}
```

### 4. What is the difference between Thread class and Runnable interface?

| Thread Class | Runnable Interface |
|---|---|
| `Thread` is a class. | `Runnable` is an interface. |
| A class extends the Thread class. | A class implements the Runnable interface. |
| The task and thread management are combined. | The task is separated from thread management. |
| Java does not allow extending another class after extending Thread. | The class can still extend another class. |
| Less flexible for task reuse. | More flexible because the same task can be passed to multiple threads or executors. |
| Suitable when customizing Thread behavior is required. | Preferred when defining a task to be executed by a thread. |

```mermaid
classDiagram
    class Runnable {
        <<interface>>
        +run()
    }
    class Thread {
        +start()
        +run()
    }
    class MyThread {
        +run()
    }
    class MyTask {
        +run()
    }
    class BaseClass
    Runnable <|.. Thread : implements
    Thread <|-- MyThread : extends
    Runnable <|.. MyTask : implements
    BaseClass <|-- MyTask : can still extend
    Thread o-- Runnable : executes task
```

**Recommendation:** Implementing `Runnable` is generally preferred because it provides better separation between the task and the thread.

### 5. What is the difference between start() and run() methods?

| start() | run() |
|---|---|
| Starts a new thread of execution. | Executes like a normal method when called directly. |
| Internally causes the JVM to execute `run()` on the new thread. | Does not create a new thread when called directly. |
| Can be called only once on a particular Thread object. | Can be called multiple times as a normal method. |
| Execution is scheduled by the JVM. | Executes on the current thread when invoked directly. |

```mermaid
sequenceDiagram
    participant Main as main thread
    participant T as Thread object t
    participant JVM
    participant New as New thread (Thread-0)

    Main->>T: t.run()
    Note over Main,T: run() executes on main thread<br/>(normal method call)
    T-->>Main: returns

    Main->>T: t.start()
    T->>JVM: request new thread
    JVM->>New: create and schedule
    New->>New: run() executes here
    Note over Main,New: main continues concurrently
```

**Example:**

```java
class MyThread extends Thread {

    @Override
    public void run() {
        System.out.println(
            Thread.currentThread().getName()
        );
    }
}

public class Main {
    public static void main(String[] args) {

        MyThread t = new MyThread();

        t.run();   // Executes on main thread

        t.start(); // Executes on a new thread
    }
}
```

Possible output:

```text
main
Thread-0
```

### 6. Can we call the run() method explicitly? Will it be treated as a thread?

Yes, we can call `run()` explicitly.

However, calling `run()` directly does not create a new thread. It executes as a normal method in the current thread.

To achieve multithreading, we must call `start()`.

### 7. Can we overload the run() method in Java?

Yes. We can overload the `run()` method by defining multiple methods with different parameter lists.

However, the JVM automatically invokes only the no-argument `run()` method when `start()` is called.

```java
class MyThread extends Thread {

    public void run() {
        System.out.println("No argument run()");
    }

    public void run(int value) {
        System.out.println("Parameterized run(): " + value);
    }
}
```

### 8. What are the different states in the lifecycle of a thread?

Java defines six thread states through the `Thread.State` enum.

1. **NEW:** A thread is created but the `start()` method has not been called.
2. **RUNNABLE:** The thread has been started and is eligible to execute or is executing.
3. **BLOCKED:** The thread is waiting to acquire a monitor lock.
4. **WAITING:** The thread waits indefinitely for another thread to perform an action.
5. **TIMED_WAITING:** The thread waits for a specified period.
6. **TERMINATED:** The thread has completed execution.

```mermaid
stateDiagram-v2
    [*] --> NEW : new Thread()
    NEW --> RUNNABLE : start()

    state RUNNABLE {
        [*] --> Ready
        Ready --> Running : scheduler picks thread
        Running --> Ready : time slice ends / yield()
    }

    RUNNABLE --> BLOCKED : waiting to enter synchronized block
    BLOCKED --> RUNNABLE : monitor lock acquired

    RUNNABLE --> WAITING : wait() / join() / LockSupport.park()
    WAITING --> RUNNABLE : notify() / notifyAll() / joined thread ends

    RUNNABLE --> TIMED_WAITING : sleep(ms) / wait(ms) / join(ms)
    TIMED_WAITING --> RUNNABLE : timeout expires / notify() / interrupt

    RUNNABLE --> TERMINATED : run() completes or exception
    TERMINATED --> [*]
```

**Important:** Running is not a separate state in Java's official `Thread.State` enum. It is included within RUNNABLE. (Ready and Running are shown inside RUNNABLE above only to illustrate this.)

### 9. What is the difference between sleep() and wait() methods?

| sleep() | wait() |
|---|---|
| Belongs to the `Thread` class. | Belongs to the `Object` class. |
| Used to pause the current thread. | Used for inter-thread communication. |
| Does not release the monitor lock. | Releases the monitor lock of the object on which it is called. |
| Can be called without a synchronized block. | Must be called while owning the object's monitor. |
| Wakes up after the specified time or interruption. | Wakes up through notification, interruption, or timeout if a timed wait is used. |

```mermaid
flowchart LR
    subgraph S["Thread.sleep(1000)"]
        direction TB
        S1["Thread holds lock"] --> S2["Sleeps 1000 ms"]
        S2 --> S3["Still holds lock<br/>(others stay blocked)"]
        S3 --> S4["Wakes up, continues"]
    end
    subgraph W["obj.wait()"]
        direction TB
        W1["Thread holds obj lock"] --> W2["Releases obj lock"]
        W2 --> W3["Waits in obj's wait set<br/>(others can take the lock)"]
        W3 --> W4["notify() received"]
        W4 --> W5["Reacquires lock, continues"]
    end
```

### 10. What is the difference between a Process and a Thread?

| Process | Thread |
|---|---|
| A process is an executing instance of a program. | A thread is an execution unit within a process. |
| Processes have separate memory spaces. | Threads within a process share memory. |
| Process creation is generally more expensive. | Thread creation is generally less expensive. |
| Communication between processes requires inter-process communication mechanisms. | Threads can communicate through shared objects. |
| A process can contain multiple threads. | A thread belongs to a process. |

```mermaid
flowchart TB
    subgraph PA["Process A (own memory space)"]
        direction TB
        HA["Shared Heap / Code / Data"]
        subgraph TA["Threads"]
            direction LR
            A1["Thread 1<br/>own stack + PC"]
            A2["Thread 2<br/>own stack + PC"]
        end
        A1 --- HA
        A2 --- HA
    end
    subgraph PB["Process B (own memory space)"]
        direction TB
        HB["Shared Heap / Code / Data"]
        B1["Thread 1<br/>own stack + PC"]
        B1 --- HB
    end
    PA <-. "IPC: pipes, sockets, files" .-> PB
```

---

## Section 2: Synchronization and Thread Safety

### 11. What is synchronization in Java?

Synchronization is a mechanism that controls access to shared resources when multiple threads execute concurrently.

It prevents multiple threads from executing a critical section simultaneously when they use the same synchronization lock.

**Example:** If two threads update the same bank account balance, synchronization helps prevent inconsistent results.

**Without synchronization (race condition):**

```mermaid
sequenceDiagram
    participant A as Thread A
    participant M as balance = 100
    participant B as Thread B

    A->>M: read balance (100)
    B->>M: read balance (100)
    A->>M: write 100 + 50 = 150
    B->>M: write 100 - 30 = 70
    Note over M: Final = 70 ❌<br/>Expected = 120
```

**With synchronization:**

```mermaid
sequenceDiagram
    participant A as Thread A
    participant M as balance = 100
    participant B as Thread B

    A->>M: acquire lock
    A->>M: read 100, write 150
    A->>M: release lock
    B->>M: acquire lock (was waiting)
    B->>M: read 150, write 120
    B->>M: release lock
    Note over M: Final = 120 ✅
```

### 12. How does the synchronized keyword work in Java?

The `synchronized` keyword provides mutual exclusion and memory visibility.

When a thread enters a synchronized method or block, it acquires the associated object's monitor lock.

Other threads attempting to acquire the same lock must wait until it is released.

```mermaid
flowchart TD
    T["Thread reaches synchronized code"] --> Q{"Is the monitor<br/>lock free?"}
    Q -- Yes --> A["Acquire lock"]
    Q -- No --> B["BLOCKED<br/>(enter entry set)"]
    B -->|lock released| Q
    A --> C["Execute critical section"]
    C --> R["Release lock on exit<br/>(even if exception)"]
    R --> N["Another blocked thread<br/>may acquire it"]
```

It can be used in two ways:

1. Synchronized method.
2. Synchronized block.

### 13. What is the difference between a synchronized method and a synchronized block?

| Synchronized Method | Synchronized Block |
|---|---|
| Locks the entire method. | Locks only a specific section of code. |
| Less granular control. | Provides more granular control. |
| Uses the current object lock for instance methods. | Allows specifying the lock object. |
| May increase lock contention unnecessarily. | Can reduce lock contention by limiting the critical section. |

```mermaid
flowchart LR
    subgraph SM["Synchronized Method"]
        direction TB
        m1["🔒 lock acquired"] --> m2["non-critical code"] --> m3["critical code"] --> m4["non-critical code"] --> m5["🔓 lock released"]
    end
    subgraph SB["Synchronized Block"]
        direction TB
        b1["non-critical code<br/>(no lock)"] --> b2["🔒 lock acquired"] --> b3["critical code"] --> b4["🔓 lock released"] --> b5["non-critical code<br/>(no lock)"]
    end
```

**Example:**

```java
class Counter {

    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    public void decrement() {
        synchronized(this) {
            count--;
        }
    }
}
```

### 14. What does the synchronized keyword actually guarantee?

The `synchronized` keyword provides two important guarantees:

1. **Mutual Exclusion:** Only one thread at a time can hold the same monitor lock.
2. **Memory Visibility:** Changes made by one thread before releasing a monitor lock become visible to another thread after it acquires the same lock.

It establishes a happens-before relationship between unlocking and subsequent locking of the same monitor.

```mermaid
sequenceDiagram
    participant A as Thread A
    participant L as Monitor lock (obj)
    participant B as Thread B

    A->>L: lock(obj)
    A->>A: x = 42
    A->>L: unlock(obj)
    Note over A,B: happens-before edge:<br/>unlock(obj) → lock(obj)
    B->>L: lock(obj)
    B->>B: reads x → guaranteed 42
    B->>L: unlock(obj)
```

**Important:** Synchronization works correctly only when the threads use the same lock to protect the shared data.

### 15. What is the difference between instance synchronization and static synchronization?

| Instance Synchronization | Static Synchronization |
|---|---|
| Locks the current object (`this`). | Locks the class-level `Class` object. |
| Different objects have different locks. | All instances share the same class-level lock. |
| Multiple threads can execute synchronized instance methods on different objects simultaneously. | Only one thread can execute a static synchronized method of that class at a time. |

```mermaid
flowchart TB
    CL["🔒 Demo.class lock<br/>(one per class)"]
    O1["Object d1<br/>🔒 d1 lock"]
    O2["Object d2<br/>🔒 d2 lock"]

    T1["Thread 1: d1.instanceMethod()"] --> O1
    T2["Thread 2: d2.instanceMethod()"] --> O2
    T3["Thread 3: Demo.staticMethod()"] --> CL
    T4["Thread 4: Demo.staticMethod()"] -.->|waits| CL
```

Threads 1 and 2 run in parallel (different locks). Thread 4 waits for Thread 3 (same class lock).

**Example:**

```java
class Demo {

    public synchronized void instanceMethod() {
        // Instance-level lock
    }

    public static synchronized void staticMethod() {
        // Class-level lock
    }
}
```

### 16. What is thread safety and why is it important?

Thread safety is the ability of a class or method to work correctly when accessed by multiple threads simultaneously.

It prevents:
- Race conditions.
- Data inconsistency.
- Unexpected results.
- Data corruption.

Thread safety is important when multiple threads access or modify shared resources.

### 17. How can we achieve thread safety in Java?

Thread safety can be achieved through several approaches:

1. **Synchronization:** Use synchronized methods or blocks.
2. **Immutable Objects:** Objects whose state cannot change after creation.
3. **Atomic Classes:** Use classes such as `AtomicInteger`.
4. **Explicit Locks:** Use `ReentrantLock`.
5. **Concurrent Collections:** Use `ConcurrentHashMap` and other concurrent collections.
6. **Volatile Keyword:** Ensure visibility of changes to shared variables.
7. **Thread-local Variables:** Use `ThreadLocal` to maintain separate values for individual threads.
8. **Minimize Shared State:** Avoid unnecessary sharing of mutable objects.

```mermaid
mindmap
  root((Thread Safety))
    Locking
      synchronized
      ReentrantLock
    Lock-free
      AtomicInteger
      volatile
    Avoid sharing
      Immutable objects
      ThreadLocal
      Minimize shared state
    Ready-made
      ConcurrentHashMap
      BlockingQueue
```

### 18. What is a deadlock in Java?

A deadlock is a situation where two or more threads are blocked indefinitely because each thread is waiting for a resource held by another thread.

**Example:**

- Thread A holds Lock 1 and waits for Lock 2.
- Thread B holds Lock 2 and waits for Lock 1.
- Neither thread can proceed.

```mermaid
flowchart LR
    TA(["Thread A"])
    TB(["Thread B"])
    L1[("Lock 1")]
    L2[("Lock 2")]

    L1 -->|held by| TA
    TA -.->|waits for| L2
    L2 -->|held by| TB
    TB -.->|waits for| L1
```

The circular wait (A → Lock 2 → B → Lock 1 → A) means neither thread can ever proceed.

### 19. How can we prevent deadlocks in Java?

Deadlocks can be prevented using the following approaches:

1. Avoid nested locks wherever possible.
2. Always acquire locks in a consistent order.
3. Lock only the resources required.
4. Avoid indefinite waiting.
5. Use `tryLock()` with a timeout when using `ReentrantLock`.

**Consistent lock ordering breaks the cycle:**

```mermaid
sequenceDiagram
    participant A as Thread A
    participant L1 as Lock 1
    participant L2 as Lock 2
    participant B as Thread B

    Note over A,B: Rule: always lock 1 before lock 2
    A->>L1: acquire ✅
    B->>L1: try acquire → waits
    A->>L2: acquire ✅
    A->>L2: release
    A->>L1: release
    B->>L1: acquire ✅
    B->>L2: acquire ✅
    Note over A,B: No circular wait → no deadlock
```

---

## Section 3: Inter-Thread Communication

### 20. How do threads communicate with each other in Java?

Java provides the following methods for inter-thread communication:

- `wait()`
- `notify()`
- `notifyAll()`

These methods belong to the `Object` class.

They allow threads to coordinate their execution based on shared conditions.

### 21. What is the purpose of wait(), notify(), and notifyAll()?

**wait():**
- Causes the current thread to wait.
- Releases the monitor lock of the object.
- Waits until notified, interrupted, or timed out if using timed wait.

**notify():**
- Wakes up one thread waiting on the object's monitor.
- The awakened thread must reacquire the lock before continuing.

**notifyAll():**
- Wakes up all threads waiting on the object's monitor.
- They compete to acquire the lock.

```mermaid
sequenceDiagram
    participant C as Consumer thread
    participant O as Shared object (monitor)
    participant P as Producer thread

    C->>O: synchronized(obj) – acquire lock
    C->>O: condition not met → obj.wait()
    Note over C,O: Consumer releases lock<br/>and enters wait set
    P->>O: synchronized(obj) – acquire lock
    P->>O: update shared data
    P->>O: obj.notify()
    Note over O: Consumer moves from<br/>wait set to entry set
    P->>O: exit synchronized – release lock
    C->>O: reacquire lock
    C->>C: recheck condition, continue
    C->>O: exit synchronized – release lock
```

**Monitor structure:**

```mermaid
flowchart LR
    ES["Entry Set<br/>(BLOCKED threads)"] -->|acquire lock| OWN["Owner<br/>(1 thread holds lock)"]
    OWN -->|"wait()"| WS["Wait Set<br/>(WAITING threads)"]
    WS -->|"notify() / notifyAll()"| ES
    OWN -->|exit synchronized| REL["Lock released"]
```

### 22. Why must wait(), notify(), and notifyAll() be called inside a synchronized block or method?

These methods operate on an object's monitor.

A thread must own the object's monitor before calling `wait()`, `notify()`, or `notifyAll()`.

Otherwise, Java throws `IllegalMonitorStateException`.

### 23. What is a BlockingQueue in Java?

A `BlockingQueue` is a thread-safe queue that supports operations where threads wait when the queue cannot currently accept or provide an element.

It is commonly used in the Producer-Consumer design pattern.

- Producer waits when the queue is full.
- Consumer waits when the queue is empty.

```mermaid
flowchart LR
    P1["Producer 1"] -->|"put()"| Q
    P2["Producer 2"] -->|"put()"| Q
    Q[["BlockingQueue<br/>[ item | item | item | _ ]"]]
    Q -->|"take()"| C1["Consumer 1"]
    Q -->|"take()"| C2["Consumer 2"]

    Q -. "full → put() blocks" .-> P1
    Q -. "empty → take() blocks" .-> C1
```

Examples:
- `ArrayBlockingQueue`
- `LinkedBlockingQueue`
- `PriorityBlockingQueue`

### 24. What is a Condition in Java concurrency?

A `Condition` provides advanced thread coordination when used with `Lock`, such as `ReentrantLock`.

It provides methods similar to the traditional `wait()` and `notify()` mechanism.

Important methods:

- `await()`: Causes the current thread to wait.
- `signal()`: Wakes up one waiting thread.
- `signalAll()`: Wakes up all waiting threads.

Unlike a single monitor wait set, one `Lock` can have **multiple** `Condition` objects:

```mermaid
flowchart TB
    L["ReentrantLock lock"]
    L --> NF["Condition notFull"]
    L --> NE["Condition notEmpty"]
    NF --> PW["Producers await() here<br/>when queue is full"]
    NE --> CW["Consumers await() here<br/>when queue is empty"]
    C["Consumer takes item"] -->|"notFull.signal()"| PW
    P["Producer adds item"] -->|"notEmpty.signal()"| CW
```

| Object monitor | Lock + Condition |
|---|---|
| `wait()` | `await()` |
| `notify()` | `signal()` |
| `notifyAll()` | `signalAll()` |
| One wait set per object | Multiple conditions per lock |

---

## Section 4: Thread Pools and Advanced Concepts

### 25. What is a Thread Pool in Java?

A thread pool is a collection of reusable worker threads that execute submitted tasks.

Instead of creating a new thread for every task, an application reuses existing threads.

Java provides the Executor framework to manage thread pools.

```mermaid
flowchart LR
    App["Application"] -->|"submit(task)"| Q[["Task Queue<br/>T5 | T6 | T7"]]
    subgraph Pool["Thread Pool (ExecutorService)"]
        W1["Worker 1<br/>running T1"]
        W2["Worker 2<br/>running T2"]
        W3["Worker 3<br/>running T3"]
    end
    Q --> W1
    Q --> W2
    Q --> W3
    W1 -->|"done → fetch next"| Q
```

### 26. What are the benefits of using a Thread Pool?

1. **Efficient Resource Management:** Reduces the overhead of creating and destroying threads.
2. **Improved Performance:** Reuses existing threads.
3. **Better Scalability:** Controls the number of concurrently executing tasks.
4. **Task Queueing:** Maintains tasks in a queue until a worker thread becomes available.
5. **Centralized Management:** Provides a standard mechanism to submit and manage tasks.

### 27. How does a Thread Pool work, and how do you decide its size?

An `ExecutorService` manages worker threads that retrieve and execute submitted tasks from a task queue.

How a `ThreadPoolExecutor` handles a newly submitted task:

```mermaid
flowchart TD
    S["Task submitted"] --> C1{"Running threads<br/>< corePoolSize?"}
    C1 -- Yes --> N1["Create new worker thread<br/>to run the task"]
    C1 -- No --> C2{"Task queue<br/>has space?"}
    C2 -- Yes --> N2["Add task to queue"]
    C2 -- No --> C3{"Running threads<br/>< maximumPoolSize?"}
    C3 -- Yes --> N3["Create extra worker thread"]
    C3 -- No --> N4["Reject task<br/>(RejectedExecutionHandler)"]
```

Thread pool size depends on the workload:

- **CPU-bound tasks:** A pool size close to the number of available CPU cores is a common starting point.
- **I/O-bound tasks:** A larger pool may be useful because threads spend time waiting for external operations.

The optimal size should be determined through workload testing and performance monitoring.

### 28. What is ExecutorService in Java?

`ExecutorService` is an interface in the `java.util.concurrent` package used to manage and execute asynchronous tasks.

It provides methods such as:

- `execute()`: Executes a Runnable task.
- `submit()`: Submits a task and returns a Future.
- `shutdown()`: Initiates an orderly shutdown.
- `shutdownNow()`: Attempts to stop executing tasks and returns tasks that have not started.
- `isTerminated()`: Checks whether all tasks have completed after shutdown.

```mermaid
classDiagram
    class Executor {
        <<interface>>
        +execute(Runnable)
    }
    class ExecutorService {
        <<interface>>
        +submit(Callable) Future
        +submit(Runnable) Future
        +shutdown()
        +shutdownNow() List
        +isTerminated() boolean
    }
    class ScheduledExecutorService {
        <<interface>>
        +schedule()
    }
    class ThreadPoolExecutor
    class Executors {
        +newFixedThreadPool(n)
        +newCachedThreadPool()
        +newSingleThreadExecutor()
    }
    Executor <|-- ExecutorService
    ExecutorService <|-- ScheduledExecutorService
    ExecutorService <|.. ThreadPoolExecutor
    Executors ..> ThreadPoolExecutor : creates
```

**ExecutorService lifecycle:**

```mermaid
stateDiagram-v2
    [*] --> Running : created
    Running --> ShuttingDown : shutdown() / shutdownNow()
    ShuttingDown --> Terminated : all tasks finished
    Terminated --> [*]
    note right of ShuttingDown : No new tasks accepted
    note right of Terminated : isTerminated() returns true
```

### 29. What is the difference between execute() and submit() methods?

| execute() | submit() |
|---|---|
| Defined in the Executor interface. | Defined in the ExecutorService interface. |
| Accepts Runnable tasks. | Accepts Runnable and Callable tasks. |
| Does not return a result. | Returns a Future object. |
| Does not provide a Future to retrieve task results. | Future can be used to retrieve results or check completion. |

```mermaid
sequenceDiagram
    participant App
    participant Ex as ExecutorService
    participant W as Worker thread

    App->>Ex: execute(runnable)
    Ex->>W: run task
    Note over App: nothing returned (void)

    App->>Ex: submit(callable)
    Ex-->>App: Future
    Ex->>W: run task
    W-->>Ex: result
    App->>Ex: future.get()
    Ex-->>App: result (blocks until ready)
```

### 30. What is a Daemon Thread in Java?

A daemon thread is a background thread that provides supporting services to other threads.

The JVM does not wait for daemon threads to finish when all user threads have completed.

Examples include certain JVM background service threads.

```mermaid
flowchart TD
    A["JVM running"] --> B{"Any user (non-daemon)<br/>threads still alive?"}
    B -- Yes --> A
    B -- No --> C["JVM exits"]
    C --> D["Remaining daemon threads<br/>are stopped abruptly"]
```

**Important:** A daemon thread can be created using `setDaemon(true)` before calling `start()`.

### 31. What is Thread Priority in Java?

Thread priority is a value that provides a scheduling hint to the thread scheduler.

Java supports priorities from 1 to 10.

- `Thread.MIN_PRIORITY` = 1
- `Thread.NORM_PRIORITY` = 5
- `Thread.MAX_PRIORITY` = 10

Higher priority does not guarantee that a thread will execute before lower-priority threads.

### 32. What is Thread Scheduler in Java?

The thread scheduler determines which runnable thread gets CPU execution.

The scheduling behavior depends on the JVM and operating system.

Developers should not depend on thread priority or scheduling order for program correctness.

```mermaid
flowchart LR
    subgraph RQ["Runnable threads"]
        T1["T1 (priority 5)"]
        T2["T2 (priority 10)"]
        T3["T3 (priority 1)"]
    end
    RQ --> S{"Thread Scheduler<br/>(JVM + OS)"}
    S --> C1["CPU Core 1"]
    S --> C2["CPU Core 2"]
```

### 33. What is Time Slicing in multithreading?

Time slicing is a scheduling technique in which the CPU allocates a limited time interval to a thread before allowing another thread to execute.

It helps multiple threads share CPU resources.

```mermaid
gantt
    title Single CPU core – time slicing
    dateFormat X
    axisFormat %s
    section Thread 1
    slice :t1a, 0, 2
    slice :t1b, 6, 8
    section Thread 2
    slice :t2a, 2, 4
    slice :t2b, 8, 10
    section Thread 3
    slice :t3a, 4, 6
    slice :t3b, 10, 12
```

### 34. What is Context Switching in multithreading?

Context switching is the process of saving the execution state of one thread and restoring the state of another thread.

It allows the CPU to switch between threads and resume their execution later.

```mermaid
sequenceDiagram
    participant T1 as Thread 1
    participant CPU
    participant OS as Scheduler / OS
    participant T2 as Thread 2

    T1->>CPU: executing
    OS->>CPU: time slice expired / interrupt
    CPU->>OS: save T1 state (PC, registers, stack pointer)
    OS->>CPU: restore T2 state
    CPU->>T2: executing
    Note over T1,T2: Later, the reverse happens<br/>and T1 resumes where it left off
```

Context switching has a cost (saving/restoring state, cache misses), which is why too many threads can reduce performance.
