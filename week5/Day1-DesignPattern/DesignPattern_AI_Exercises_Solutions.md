# Week 5: AI Refactoring and Design Pattern Exercises

Worked examples for the four exercises in `AI-Refactoring-and-Pattern-Recommendations.pptx`. The workshop does not provide a participant's old 150-line class or shipping prices, so the examples use the supplied `OrderService` and clearly labeled sample shipping prices.

## Exercise 1: Find and rank code smells

The slide's `OrderService.process(...)` mixes pricing, database writes, and notifications. Ranked by risk:

1. **SQL injection:** `email` is concatenated into SQL. An attacker-controlled email can alter the query.
2. **Swallowed database errors:** `catch (Exception e) { }` hides failed writes and reports success.
3. **Unclosed JDBC resource:** the `Statement` is not closed; use try-with-resources.
4. **Unsafe persistence design:** SQL columns and values are assembled manually, and the SQL has no explicit column list.
5. **Multiple responsibilities:** pricing, persistence, and notifications all live in one method.
6. **Type-code conditional:** strings such as `REGULAR` and `VIP` select behavior and can drift or be misspelled.
7. **Magic numbers:** `1.18`, `1.08`, and `0.98` have no names or explanation.
8. **Long parameter list and Boolean flags:** `sendSms` and `sendEmail` make calls hard to read and add combinations of behavior.
9. **Money represented as `double`:** binary floating point can produce inaccurate monetary values; use `BigDecimal` with an explicit rounding rule.

Do not apply all patterns at once. First characterize current outputs for each customer type, including an unknown type (the supplied code returns zero), then fix SQL safety and error handling in separate changes. Extract pricing and notifications only after the tests pass.

## Exercise 2: Replace shipping switch with Strategy

The assignment gives shipping types but no price table. These sample prices are assumptions for demonstrating the pattern: standard `$5.00`, express `$10.00`, overnight `$20.00`. Replace them with trainer-approved values if provided.

```java
import java.math.BigDecimal;

public interface ShippingStrategy {
    BigDecimal cost();
}

public final class StandardShipping implements ShippingStrategy {
    @Override public BigDecimal cost() { return new BigDecimal("5.00"); }
}

public final class ExpressShipping implements ShippingStrategy {
    @Override public BigDecimal cost() { return new BigDecimal("10.00"); }
}

public final class OvernightShipping implements ShippingStrategy {
    @Override public BigDecimal cost() { return new BigDecimal("20.00"); }
}

public final class ShippingService {
    public BigDecimal quote(ShippingStrategy strategy) {
        if (strategy == null) throw new IllegalArgumentException("strategy is required");
        return strategy.cost();
    }
}
```

JUnit 5 characterization tests for the assumed prices:

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ShippingServiceTest {
    private final ShippingService service = new ShippingService();

    @Test void standardPriceIsPreserved() {
        assertEquals(new BigDecimal("5.00"), service.quote(new StandardShipping()));
    }

    @Test void expressPriceIsPreserved() {
        assertEquals(new BigDecimal("10.00"), service.quote(new ExpressShipping()));
    }

    @Test void overnightPriceIsPreserved() {
        assertEquals(new BigDecimal("20.00"), service.quote(new OvernightShipping()));
    }
}
```

The caller selects the strategy once (for example, from a validated checkout option) and passes it to the service. Each strategy is independently testable; adding a shipping type adds a class instead of changing the service's conditional.

## Exercise 3: Three thread-safe Singleton implementations

### Synchronized accessor

```java
public final class SynchronizedSingleton {
    private static SynchronizedSingleton instance;
    private SynchronizedSingleton() {}

    public static synchronized SynchronizedSingleton getInstance() {
        if (instance == null) instance = new SynchronizedSingleton();
        return instance;
    }
}
```

This is lazy and thread-safe. Synchronization occurs on every access, which may matter in a frequently called hot path.

### Initialization-on-demand holder

```java
public final class HolderSingleton {
    private HolderSingleton() {}

    private static class Holder {
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
```

This is lazy and thread-safe through class initialization; calls do not synchronize after initialization.

### Enum Singleton

```java
public enum EnumSingleton {
    INSTANCE;

    public void performOperation() {
        // Shared operation
    }
}
```

Enum construction is thread-safe and serialization-safe by Java's enum rules. It initializes when the enum class is initialized, so it is not the same lazy behavior as the holder unless access itself is deferred through another holder.

| Implementation | Lazy creation | Thread-safe | Serialization protection | Main trade-off |
|---|---|---|---|---|
| Synchronized accessor | Yes | Yes | Requires custom handling | Simple; synchronized every call |
| Holder | Yes | Yes | Requires custom handling | Lazy without locking each call |
| Enum | On class initialization | Yes | Yes | Very robust; less flexible for inheritance/configuration |

Use a Singleton only when one shared instance is a real requirement. For application services, constructor injection usually makes tests and dependencies clearer.

## Exercise 4: Weather app pattern consultation

**Problem:** a weather station receives new readings; the display, logger, and alert service each need the same update.

**Recommendation:** use Observer for a small, in-process application. The station publishes readings to registered observers and does not depend on their concrete classes. An event bus becomes reasonable when many unrelated modules or asynchronous delivery are required.

```java
import java.util.ArrayList;
import java.util.List;

interface WeatherObserver {
    void onReading(double temperatureC, double humidityPercent);
}

final class WeatherStation {
    private final List<WeatherObserver> observers = new ArrayList<>();

    void subscribe(WeatherObserver observer) {
        if (observer == null) throw new IllegalArgumentException("observer is required");
        observers.add(observer);
    }

    void unsubscribe(WeatherObserver observer) {
        observers.remove(observer);
    }

    void publish(double temperatureC, double humidityPercent) {
        for (WeatherObserver observer : new ArrayList<>(observers)) {
            observer.onReading(temperatureC, humidityPercent);
        }
    }
}
```

`WeatherDisplay`, `WeatherLogger`, and `WeatherAlertService` implement `WeatherObserver`. The copied list avoids a concurrent-modification error if an observer subscribes or unsubscribes while an update is being delivered. Production code should also define how observer failures are reported so one failing listener does not silently hide other failures.

```mermaid
classDiagram
    class WeatherObserver {
        <<interface>>
        +onReading(temperatureC, humidityPercent)
    }
    class WeatherStation {
        -observers: List~WeatherObserver~
        +subscribe(observer)
        +unsubscribe(observer)
        +publish(temperatureC, humidityPercent)
    }
    class WeatherDisplay
    class WeatherLogger
    class WeatherAlertService
    WeatherObserver <|.. WeatherDisplay
    WeatherObserver <|.. WeatherLogger
    WeatherObserver <|.. WeatherAlertService
    WeatherStation o--> WeatherObserver : notifies
```

### AI use and review record

AI tool used: ChatGPT in Codex. The record below describes the prompts and the reviewed output for these worked examples.

| Exercise | Prompt used | Generated result | Review, changes, or rejected suggestions |
|---|---|---|---|
| Code smells | “Review the supplied OrderService and rank the code smells by impact. Do not rewrite it. Include the concrete risk for each finding.” | A ranked review of SQL injection, swallowed exceptions, mixed responsibilities, type codes, magic numbers, long parameters, and money precision. | Kept the ranking tied to the actual slide code; added the unclosed `Statement` and explained the existing unknown-type behavior before recommending refactoring. |
| Strategy | “Refactor the STANDARD/EXPRESS/OVERNIGHT shipping switch to Strategy. Preserve current behavior, write characterization tests, and state any assumptions because the prompt gives no rates.” | Strategy interface, one implementation per shipping option, and tests. | Used explicit sample prices only as labeled assumptions; rejected presenting them as assignment-provided facts. |
| Singleton | “Show synchronized accessor, initialization-on-demand holder, and enum Singleton implementations. Compare laziness, thread safety, and serialization.” | Three Java implementations and a comparison. | Clarified that enum initialization is safe but differs from holder laziness; recommended dependency injection when singleton identity is not a requirement. |
| Observer | “Recommend a pattern for a weather station that updates display, logger, and alerts. Give Java code, a Mermaid class diagram, trade-offs, and a test plan.” | Observer design with subscribe, unsubscribe, and publish operations. | Added listener cleanup, defensive iteration during notification, and a note to define observer-failure behavior. |

The shipping rates are assumptions. The deck does not specify them; use course-provided rates if they exist elsewhere.
