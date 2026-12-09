# Kotlin Testing

This example demonstrates **testing Kotlin applications using JUnit Jupiter, AssertJ, and Spring Boot's testing support**.

It focuses on writing unit tests for Kotlin classes, testing service-layer behavior independently of Spring, verifying exception handling, and testing Spring-managed components using the Spring application context.

The example demonstrates how Kotlin applications can be tested at different levels while taking advantage of Kotlin language features and familiar Spring testing tools.

## What This Example Demonstrates

- Writing Kotlin unit tests using JUnit Jupiter.
- Using AssertJ for readable assertions.
- Organizing test classes and test source directories.
- Using `@BeforeEach` to initialize test objects.
- Testing ordinary Kotlin classes without Spring.
- Testing service classes with manually constructed dependencies.
- Testing expected exceptions using `assertThatThrownBy`.
- Testing Spring-managed components.
- Loading the Spring application context with `@SpringBootTest`.
- Injecting dependencies into test classes using `@Autowired`.
- Using Kotlin's `lateinit` modifier for test dependency injection.
- Understanding the difference between unit tests and integration tests.

---

## Kotlin Testing

Kotlin runs on the JVM and is compatible with Java testing frameworks and libraries.

This means Kotlin applications can use established Java testing tools such as:

- **JUnit Jupiter:** Provides the testing framework and lifecycle annotations.
- **AssertJ:** Provides a fluent API for writing assertions.
- **Spring Boot Test:** Provides support for testing Spring Boot applications.
- **Spring Test:** Provides infrastructure for testing Spring applications.

Kotlin also supports concise test syntax through features such as primary constructors, properties, and lambda expressions.

A typical Kotlin testing setup can be represented as:

```text
Kotlin Application
        │
        ▼
   Test Classes
        │
        ├──────────────────┐
        │                  │
        ▼                  ▼
    Unit Tests       Integration Tests
        │                  │
        ▼                  ▼
   JUnit Jupiter      Spring Boot Test
        │                  │
        ▼                  ▼
      AssertJ       Spring Application
                         Context
```

This example demonstrates both approaches.

---

## Project Structure

### Main Application

`KotlinTestingApplication.kt` is the entry point of the Spring Boot application.

### Calculator

`Calculator.kt` is a plain Kotlin class that provides basic arithmetic operations.

It does not depend on Spring, making it suitable for demonstrating isolated unit testing.

### Greeting Formatter

`GreetingFormatter.kt` is a Spring-managed component responsible for formatting greeting messages.

### Greeting Service

`GreetingService.kt` provides greeting operations and delegates message formatting to `GreetingFormatter`.

It also validates input before processing a greeting.

### Tests

The example contains three test classes:

- `CalculatorTest.kt`: Tests arithmetic operations and exception handling.
- `GreetingServiceTest.kt`: Tests service behavior without starting Spring.
- `KotlinTestingApplicationTest.kt`: Tests Spring application context initialization and dependency injection.

---

## Testing Dependencies

The example uses the following Maven dependencies:

```xml
<dependency>
    <groupId>org.jetbrains.kotlin</groupId>
    <artifactId>kotlin-stdlib</artifactId>
    <version>${kotlin.version}</version>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter</artifactId>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

### Kotlin Standard Library

`kotlin-stdlib` provides the Kotlin standard library required by Kotlin applications.

### Spring Boot Starter

`spring-boot-starter` provides the core Spring Boot application infrastructure.

### Spring Boot Starter Test

`spring-boot-starter-test` provides the testing dependencies commonly used in Spring Boot applications, including:

- JUnit Jupiter.
- AssertJ.
- Mockito.
- Spring Test.

### JUnit Jupiter

`junit-jupiter` provides the JUnit 5 programming model used to write and execute tests.

The dependency versions are managed through the repository's Maven dependency management.

---

## JUnit Jupiter

JUnit Jupiter provides the annotations and testing infrastructure used throughout this example.

The main annotations demonstrated are:

- `@Test`
- `@BeforeEach`
- `@SpringBootTest`

### `@Test`

The `@Test` annotation identifies a method as a test method.

For example:

```kotlin
@Test
fun shouldAddTwoNumbers() {
    assertThat(calculator.add(10, 5)).isEqualTo(15)
}
```

JUnit discovers and executes the method as part of the test suite.

### `@BeforeEach`

The `@BeforeEach` annotation identifies a method that JUnit executes before every test method in the test class.

For example:

```kotlin
@BeforeEach
fun setUp() {
    calculator = Calculator()
}
```

This initializes a fresh `Calculator` instance before each test.

Using `@BeforeEach` helps keep tests independent because one test does not need to rely on the state left behind by another test.

---

## AssertJ

AssertJ provides a fluent API for writing readable assertions.

Instead of using basic equality checks, tests can express expectations in a way that closely resembles natural language.

For example:

```kotlin
assertThat(calculator.add(10, 5)).isEqualTo(15)
```

This reads as:

> Assert that the result of adding 10 and 5 is equal to 15.

Other assertions used in this example include:

```kotlin
assertThat(value).isZero()
assertThat(value).isNotNull()
assertThat(value).isEqualTo(expected)
```

AssertJ also supports exception assertions through `assertThatThrownBy`.

```kotlin
assertThatThrownBy {
    calculator.divide(10, 0)
}.isInstanceOf(ArithmeticException::class.java)
```

This verifies that the supplied operation throws the expected exception.

---

## Unit Testing Plain Kotlin Classes

The example begins with `Calculator`, a plain Kotlin class that does not use Spring annotations or require an application context.

```kotlin
class Calculator {

    fun add(first: Int, second: Int): Int {
        return first + second
    }

    fun subtract(first: Int, second: Int): Int {
        return first - second
    }

    fun multiply(first: Int, second: Int): Int {
        return first * second
    }

    fun divide(first: Int, second: Int): Int {
        return first / second
    }
}
```

The class provides four arithmetic operations.

Because it has no external dependencies, it can be instantiated directly in a test.

### Calculator Test Setup

The test class initializes the calculator using `@BeforeEach`:

```kotlin
class CalculatorTest {

    private lateinit var calculator: Calculator

    @BeforeEach
    fun setUp() {
        calculator = Calculator()
    }
}
```

This demonstrates two Kotlin features.

**`lateinit`**

Kotlin normally requires non-null properties to be initialized when they are declared or through a constructor.

The `lateinit` modifier allows a property to be initialized later.

It is useful when an object is initialized by a test lifecycle method rather than directly in its declaration.

**Property access**

Kotlin allows properties to be accessed without explicit getter method calls.

For example:

```kotlin
calculator
```

The test can use the property directly after initialization.

### Testing Arithmetic Operations

The example verifies each arithmetic operation independently.

Addition:

```kotlin
@Test
fun shouldAddTwoNumbers() {
    assertThat(calculator.add(10, 5)).isEqualTo(15)
}
```

Subtraction:

```kotlin
@Test
fun shouldSubtractTwoNumbers() {
    assertThat(calculator.subtract(10, 5)).isEqualTo(5)
}
```

Multiplication:

```kotlin
@Test
fun shouldMultiplyTwoNumbers() {
    assertThat(calculator.multiply(10, 5)).isEqualTo(50)
}
```

Division:

```kotlin
@Test
fun shouldDivideTwoNumbers() {
    assertThat(calculator.divide(10, 5)).isEqualTo(2)
}
```

These tests demonstrate how to verify the expected output of individual functions.

### Testing Boundary and Negative Results

Tests should also cover values that produce different or less obvious outcomes.

For example, adding opposite numbers should produce zero:

```kotlin
@Test
fun shouldReturnZeroWhenAddingOppositeNumbers() {
    assertThat(calculator.add(10, -10)).isZero()
}
```

Subtracting a larger number from a smaller number should produce a negative result:

```kotlin
@Test
fun shouldReturnNegativeResultWhenSubtractingLargerNumber() {
    assertThat(calculator.subtract(5, 10)).isEqualTo(-5)
}
```

These tests verify that the operations behave correctly beyond their ordinary positive-number examples.

---

## Testing Exceptions

Testing is not limited to verifying successful operations.

It is also important to verify how application code behaves when invalid operations occur.

The calculator uses integer division:

```kotlin
fun divide(first: Int, second: Int): Int {
    return first / second
}
```

Dividing an integer by zero throws an `ArithmeticException` on the JVM.

The example verifies this behavior:

```kotlin
@Test
fun shouldThrowArithmeticExceptionWhenDividingByZero() {
    assertThatThrownBy {
        calculator.divide(10, 0)
    }.isInstanceOf(ArithmeticException::class.java)
}
```

The `assertThatThrownBy` method accepts a lambda containing the operation being tested.

The assertion then verifies the type of exception thrown.

This is useful when testing:

- Invalid input.
- Unsupported operations.
- Failed validation.
- Unexpected application states.
- Error-handling behavior.

Testing exceptions helps ensure that application code fails in predictable ways.

---

## Unit Testing Service Classes

The example also tests a service class that depends on another component.

`GreetingFormatter` formats greeting messages:

```kotlin
@Component
class GreetingFormatter {

    fun format(name: String): String {
        return "Hello, $name!"
    }
}
```

`GreetingService` delegates message formatting to this component:

```kotlin
@Service
class GreetingService(
    private val greetingFormatter: GreetingFormatter
) {

    fun greet(name: String): String {
        require(name.isNotBlank()) {
            "Name must not be blank."
        }

        return greetingFormatter.format(name)
    }
}
```

The service uses constructor injection to receive `GreetingFormatter`.

It also uses Kotlin's `require` function to validate the supplied name.

### Understanding `require`

Kotlin provides `require` as a standard validation function.

```kotlin
require(name.isNotBlank()) {
    "Name must not be blank."
}
```

When the condition is false, `require` throws an `IllegalArgumentException`.

When the condition is true, execution continues.

In this example:

- A non-empty name is accepted.
- A name containing only whitespace is rejected.
- An empty string is rejected.

This provides an opportunity to test both successful service operations and validation failures.

---

## Testing a Service Without Spring

The service test creates its dependencies manually:

```kotlin
class GreetingServiceTest {

    private lateinit var greetingService: GreetingService

    @BeforeEach
    fun setUp() {
        greetingService = GreetingService(GreetingFormatter())
    }
}
```

The `GreetingService` instance receives a manually constructed `GreetingFormatter`.

No Spring application context is started.

This is an important distinction: a class can use Spring annotations and constructor injection while still being tested independently of Spring.

The test directly exercises the service's behavior.

### Testing Successful Operations

The test verifies that the service returns the expected greeting:

```kotlin
@Test
fun shouldReturnFormattedGreeting() {
    assertThat(greetingService.greet("Moses"))
        .isEqualTo("Hello, Moses!")
}
```

It also verifies that different names produce the corresponding greetings:

```kotlin
@Test
fun shouldReturnGreetingForDifferentNames() {
    assertThat(greetingService.greet("John"))
        .isEqualTo("Hello, John!")
}
```

### Testing Input Validation

The service rejects an empty name:

```kotlin
@Test
fun shouldThrowIllegalArgumentExceptionWhenNameIsBlank() {
    assertThatThrownBy {
        greetingService.greet("")
    }.isInstanceOf(IllegalArgumentException::class.java)
}
```

It also rejects a name containing only whitespace:

```kotlin
@Test
fun shouldThrowIllegalArgumentExceptionWhenNameContainsOnlyWhitespace() {
    assertThatThrownBy {
        greetingService.greet("   ")
    }.isInstanceOf(IllegalArgumentException::class.java)
}
```

These tests verify the service's validation behavior without requiring Spring to initialize its dependencies.

---

## Unit Tests vs Integration Tests

The example demonstrates two different testing approaches.

### Unit Testing

Unit tests focus on individual classes or components.

They usually avoid starting the Spring application context.

For example:

```kotlin
val greetingService = GreetingService(GreetingFormatter())

assertThat(greetingService.greet("Moses")).isEqualTo("Hello, Moses!")
```

The test creates the objects directly and verifies their behavior.

Unit tests are generally faster because they do not require Spring application initialization.

### Integration Testing

Integration tests verify that multiple application components work together within their intended infrastructure.

In a Spring application, this can involve loading the application context and allowing Spring to manage dependencies.

For example:

```kotlin
@SpringBootTest
class KotlinTestingApplicationTest {

    @Autowired
    private lateinit var greetingService: GreetingService
}
```

Spring creates the application components and injects the required dependencies.

The test therefore verifies more than the behavior of an individual class.

It also checks that the Spring application configuration and dependency injection work correctly.

### Comparison

| Aspect          | Unit Testing                | Integration Testing                      |
|-----------------|-----------------------------|------------------------------------------|
| Main purpose    | Verify individual behavior  | Verify component integration             |
| Spring context  | Usually not required        | Loaded when using `@SpringBootTest`      |
| Object creation | Usually manual              | Managed by Spring                        |
| Dependencies    | Directly supplied or mocked | Resolved through the application context |
| Execution       | Generally faster            | Generally slower                         |
| Example         | `CalculatorTest`            | `KotlinTestingApplicationTest`           |

Both approaches are important. Unit tests help verify individual behavior, while integration tests verify that application components work together.

---

## Testing a Spring Boot Application

The final test class verifies that Spring Boot can initialize the application context and inject the required dependencies.

```kotlin
@SpringBootTest
class KotlinTestingApplicationTest {

    @Autowired
    private lateinit var greetingService: GreetingService

    @Test
    fun shouldLoadApplicationContext() {
        assertThat(greetingService).isNotNull()
    }

    @Test
    fun shouldInjectGreetingFormatterIntoGreetingService() {
        assertThat(greetingService.greet("Moses")).isEqualTo("Hello, Moses!")
    }
}
```

### `@SpringBootTest`

`@SpringBootTest` tells Spring Boot to create an application context for the test.

This allows the test to use the application's actual Spring configuration and registered components.

In this example, Spring discovers:

- `KotlinTestingApplication`.
- `GreetingFormatter`.
- `GreetingService`.

It then creates the beans and resolves their dependencies.

### `@Autowired`

The test uses `@Autowired` to request the `GreetingService` bean:

```kotlin
@Autowired
private lateinit var greetingService: GreetingService
```

Spring injects the bean when preparing the test instance.

### Why `lateinit`?

Kotlin does not allow a non-null property to remain uninitialized.

However, Spring performs dependency injection after creating the test instance.

The `lateinit` modifier allows the property to be initialized by Spring later.

This makes field injection possible in Kotlin test classes without declaring the property as nullable.

### Testing Application Context Initialization

The first test verifies that the application context successfully provides the service:

```kotlin
@Test
fun shouldLoadApplicationContext() {
    assertThat(greetingService).isNotNull()
}
```

If the application context cannot initialize or the required bean cannot be injected, the test fails.

### Testing Dependency Injection

The second test verifies that the injected service can perform its operation:

```kotlin
@Test
fun shouldInjectGreetingFormatterIntoGreetingService() {
    assertThat(greetingService.greet("Moses")).isEqualTo("Hello, Moses!")
}
```

This demonstrates that Spring successfully created `GreetingService` and supplied its `GreetingFormatter` dependency.

---

## Test Execution Flow

The example separates tests into three groups:

```text
                    Kotlin Testing
                          │
          ┌───────────────┼────────────────┐
          │               │                │
          ▼               ▼                ▼
     CalculatorTest  GreetingServiceTest  ApplicationTest
          │               │                │
          ▼               ▼                ▼
     Calculator      GreetingService   Spring Boot Context
          │               │                │
          ▼               ▼                ▼
      Arithmetic      Manual Dependency  Autowired Beans
      Operations         Creation             │
          │               │                  ▼
          ▼               ▼              Integration
      JUnit +          JUnit +             Verification
      AssertJ          AssertJ
```

This organization makes the purpose of each test class clear.

---

## Test Coverage

The example contains three test classes.

| Test Class                     | Number of Tests | Purpose                                                                  |
|--------------------------------|----------------:|--------------------------------------------------------------------------|
| `CalculatorTest`               |               7 | Tests arithmetic operations and exception handling                       |
| `GreetingServiceTest`          |               4 | Tests service behavior and input validation without Spring               |
| `KotlinTestingApplicationTest` |               2 | Tests Spring application context initialization and dependency injection |
| **Total**                      |          **13** |                                                                          |

The tests cover:

- Successful arithmetic operations.
- Negative and zero results.
- Division by zero.
- Successful greeting generation.
- Different greeting inputs.
- Empty and whitespace-only input validation.
- Spring application context initialization.
- Spring dependency injection.

---

## Running the Example

From the repository root:

```bash
mvn -pl 12-kotlin/kotlin-testing spring-boot:run
```

The application starts using the `KotlinTestingApplication` entry point.

This example focuses on testing rather than exposing HTTP endpoints, so the primary way to explore its behavior is through the test suite.

---

## Running the Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-testing test
```

To clean and test the module together with its required Maven projects:

```bash
mvn -pl 12-kotlin/kotlin-testing -am clean test
```

All 13 tests should pass.

---

## Key Takeaways

- Kotlin applications can use established JVM testing frameworks such as JUnit Jupiter.
- AssertJ provides a fluent API for writing readable assertions.
- `@Test` identifies test methods.
- `@BeforeEach` initializes test objects before every test.
- `lateinit` allows Kotlin properties to be initialized after object creation.
- Plain Kotlin classes can be tested without starting Spring.
- Service classes can be instantiated directly to test their behavior independently of Spring.
- `assertThatThrownBy` verifies expected exceptions.
- Kotlin's `require` function provides a convenient way to validate input.
- `@SpringBootTest` loads the Spring application context for integration testing.
- `@Autowired` injects Spring-managed dependencies into test classes.
- Unit tests and integration tests serve different but complementary purposes.

---

## Next Example

The next example will explore **Coroutines**, including Kotlin coroutine fundamentals, suspending functions, structured concurrency, and integrating coroutines with Spring applications.
