# JUnit, Maven, and Java Logging Interview Answers

## JUnit and Mockito

1. **What is JUnit?** JUnit is a Java framework for writing and running automated tests, especially unit tests.
2. **How is JUnit 5 different from JUnit 4?** JUnit 5 separates the Platform, Jupiter programming model, and Vintage engine; it also uses `org.junit.jupiter` APIs and supports extension-based customization.
3. **Advantages of automated unit tests?** They catch regressions quickly, repeat checks consistently, and document expected behavior.
4. **What makes a good unit test?** It is focused, deterministic, independent, readable, and checks observable behavior.
5. **JUnit 5 lifecycle annotations?** `@BeforeAll`, `@BeforeEach`, `@AfterEach`, and `@AfterAll` run setup and cleanup around tests.
6. **Lifecycle order?** `@BeforeAll` runs once, then each test gets `@BeforeEach`, `@Test`, and `@AfterEach`; `@AfterAll` runs once after the class.
7. **Purpose of `@DisplayName`?** It gives a test or class a readable name in reports.
8. **Purpose of `@Nested`?** It groups related tests inside a non-static inner test class.
9. **Purpose of `@Tag`?** It labels tests so build tools can include or exclude groups.
10. **Skip or conditionally run a test?** Use `@Disabled` to skip it, or JUnit assumptions and conditional annotations to run it only when conditions hold.
11. **Test that a method throws?** Use `assertThrows(ExpectedException.class, () -> callMethod())` and inspect the returned exception if needed.
12. **`assertEquals`, `assertSame`, and `assertAll`?** `assertEquals` compares values, `assertSame` checks object identity, and `assertAll` runs several assertions while reporting all failures.
13. **Parameterized tests?** A single test method runs repeatedly with different supplied inputs, such as `@ValueSource` or `@CsvSource`.
14. **Test a `void` method?** Check its state changes, returned collaborator interactions with a mock, or expected exception.
15. **Test several input parameters?** Use a parameterized test with a source such as `@CsvSource` or `@MethodSource`.
16. **What is Mockito?** Mockito is a mocking library used to create test doubles and verify interactions with dependencies.
17. **How does JUnit work with Mockito?** JUnit runs the test lifecycle; Mockito supplies and manages mocks through its JUnit extension or explicit initialization.
18. **`@Mock` vs `@InjectMocks`?** `@Mock` creates a dependency double; `@InjectMocks` creates the class under test and injects available mocks.
19. **Purpose of `@ExtendWith(MockitoExtension.class)`?** It initializes Mockito annotations and integrates mock lifecycle with JUnit Jupiter.
20. **`when`, `thenReturn`, and `verify`?** `when(mock.call())` selects a behavior, `thenReturn(value)` defines its result, and `verify(mock).call()` checks that the interaction occurred.

## Maven Fundamentals

1. **What is Maven?** Maven is a convention-based build and dependency-management tool for Java projects.
2. **What is `pom.xml`?** The Project Object Model declares project coordinates, dependencies, plugins, build settings, and metadata.
3. **Maven vs Ant?** Maven uses declarative configuration and standard lifecycle conventions; Ant uses more procedural task scripts.
4. **Why use Maven in enterprise projects?** It standardizes builds, resolves dependencies, runs tests, packages artifacts, and supports repeatable CI builds.
5. **What is a Maven dependency?** It is an external library declared by coordinates; Maven resolves it from local and remote repositories and caches it locally.
6. **Repository types?** The local repository is the machine's cache, Central is Maven's default public repository, and remote repositories are other configured artifact servers.
7. **Where are dependencies stored locally?** In the local Maven repository, usually under the user's home directory.
8. **Default local repository?** `~/.m2/repository` on Unix-like systems or `%USERPROFILE%\\.m2\\repository` on Windows.
9. **Missing dependency in local cache?** Maven tries configured remote repositories; the build fails if it cannot find or download the artifact.
10. **Configure a custom repository?** Add a `<repository>` entry in the POM or configure a mirror/repository in `settings.xml`.
11. **`dependencies` vs `dependencyManagement`?** `dependencies` adds libraries to the project; `dependencyManagement` centralizes versions and settings for dependencies declared elsewhere.
12. **Add an external JAR?** Prefer publishing it to a repository and declaring its coordinates; for a local exercise, install it with `mvn install:install-file` rather than relying on a machine-specific `system` path.
13. **Transitive dependency?** A library that Maven brings in because a declared dependency itself depends on it.
14. **Resolve a dependency conflict?** Inspect `mvn dependency:tree`, then pin the intended version or exclude an unwanted transitive dependency.
15. **SNAPSHOT vs RELEASE?** A SNAPSHOT is a changing development build; a release version is intended to be immutable and reproducible.

## Maven Lifecycle and Commands

1. **Three Maven lifecycles?** `clean` removes generated output, `default` builds and deploys artifacts, and `site` creates project documentation.
2. **Lifecycle, phase, and goal?** A lifecycle is an ordered set of phases; a phase is a named build step; a goal is a plugin task bound to a phase or run directly.
3. **Important default phases?** `validate`, `compile`, `test`, `package`, `verify`, `install`, and `deploy` are common milestones.
4. **What do those phases do?** Validate checks the project, compile builds main code, test runs tests, package creates an artifact, verify runs checks, install stores it locally, and deploy publishes it remotely.
5. **What happens with `mvn clean install`?** Maven cleans generated output, then runs the default lifecycle through compilation, tests, packaging, verification, and local installation.
6. **Why does `clean` remove `target`?** `target` contains generated files; clearing it prevents stale outputs from affecting a fresh build.
7. **`compile`, `test`, `package`, and `install`?** They respectively compile main code, compile and run tests, build the package after earlier phases, and install the package in the local repository.
8. **Does `mvn package` run JUnit tests?** Yes, the default lifecycle reaches the `test` phase before packaging unless tests are skipped or disabled.
9. **`install` vs `deploy`?** `install` publishes to the local repository; `deploy` publishes to a configured remote repository.
10. **Run a plugin goal directly?** Yes, for example `mvn compiler:compile` invokes a plugin goal without explicitly naming the full lifecycle.
11. **Run one test class?** `mvn -Dtest=ClassNameTest test`.
12. **Skip test execution?** Use `mvn -DskipTests package`.
13. **`-DskipTests` vs `-Dmaven.test.skip=true`?** `skipTests` skips running tests but usually still compiles them; `maven.test.skip` skips both test compilation and execution.
14. **Purpose of `mvn clean install`?** It builds from clean generated output, runs the normal checks, packages the app, and puts the artifact in the local repository.
15. **Purpose of `mvn dependency:tree`?** It displays direct and transitive dependencies, including versions, to help diagnose conflicts.

## Java Logging

1. **What is logging and why use it?** Logging records runtime events so developers and operators can diagnose behavior and failures.
2. **`System.out.println` vs a logging framework?** `println` is unstructured console output; a framework supports levels, formatting, filtering, and configurable destinations.
3. **Advantages of logging?** Logs can include timestamps and context, be filtered by severity, written to files or services, and rotated.
4. **Popular frameworks?** Java Util Logging is built in; Log4j and Logback are implementations; SLF4J is a logging facade.
5. **What is SLF4J?** It is a facade API that lets application code use a consistent logging interface with a selected backend such as Logback or Log4j.
6. **Logging vs exception handling?** Exception handling controls failure flow; logging records useful information about events or failures.
7. **How do you add logging?** Add an API and backend dependency, create a logger for the class, and log with suitable levels and context.
8. **Common logging levels?** TRACE, DEBUG, INFO, WARN, and ERROR; Log4j also defines FATAL.
9. **Level meanings?** TRACE is very detailed, DEBUG is diagnostic, INFO is normal operation, WARN is a recoverable concern, ERROR is a failed operation, and FATAL is a severe application failure in Log4j.
10. **DEBUG vs INFO?** DEBUG supports developer diagnosis; INFO reports significant normal events.
11. **WARN vs ERROR?** WARN signals a problem that may be recoverable; ERROR means an operation failed or needs attention.
12. **TRACE vs DEBUG?** TRACE is finer-grained and usually more verbose than DEBUG.
13. **What is shown at INFO?** INFO and more severe levels such as WARN and ERROR are shown; DEBUG and TRACE are suppressed.
14. **Can levels change without source edits?** Yes, configure the logging backend through properties, XML, environment, or the application's configuration system.
15. **Configure Spring Boot logging?** Set keys such as `logging.level.root=INFO` or `logging.level.com.example=DEBUG` in `application.properties`.
16. **Different levels by package?** Set package-specific logger levels in the backend configuration or Spring Boot properties.
17. **Write logs to a file?** Configure a file appender or set a supported `logging.file.name` property in Spring Boot.
18. **What is log rotation?** It archives or deletes old log files and starts new ones so storage does not grow without limit.
19. **Synchronous vs asynchronous logging?** Synchronous logging writes on the caller's thread; asynchronous logging queues events to reduce application-thread delay, with added configuration and delivery trade-offs.
20. **Logging best practices?** Use meaningful levels, include stable identifiers and context, avoid secrets and personal data, keep messages actionable, and configure retention and access controls.
