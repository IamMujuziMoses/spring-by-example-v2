# Kotlin Configuration

This example demonstrates **Spring Java-based configuration using Kotlin**.

It focuses on how Kotlin classes can be registered as Spring beans using `@Configuration` and `@Bean`, how Spring manages those beans, and how dependencies are injected between them.

The example uses Spring's `AnnotationConfigApplicationContext` to create and manage an application context without requiring Spring Boot.

## What This Example Demonstrates

- Spring Java-based configuration written in Kotlin.
- The `@Configuration` annotation.
- The `@Bean` annotation.
- Registering Kotlin classes as Spring beans.
- Defining bean dependencies through factory method parameters.
- Constructor-based dependency injection.
- Retrieving beans by name and type.
- Spring's default singleton bean scope.
- Managing the application context with Kotlin's `use` function.
- Testing Spring configuration with JUnit and AssertJ.

---

## What Is Spring Configuration?

Spring configuration defines how an application is assembled.

It tells the Spring container which objects to create, how those objects should be configured, and how their dependencies should be connected.

Spring supports several configuration approaches, including:

- XML-based configuration.
- Annotation-based component scanning.
- Java-based configuration using `@Configuration` and `@Bean`.

Kotlin can use the same annotation-based configuration model as Java.

Instead of declaring configuration in XML, this example uses Kotlin classes and functions to define the application context.

---

## GreetingFormatter

`GreetingFormatter` is a simple Kotlin class responsible for formatting greeting messages.

```kotlin
class GreetingFormatter {

    fun format(name: String): String {
        return "Hello, $name!"
    }
}
```

The class contains a single function that accepts a name and returns a formatted greeting.

For example:

```kotlin
val formatter = GreetingFormatter()

println(formatter.format("Moses"))
```

Output:

```text
Hello, Moses!
```

The class does not depend on Spring directly. It is an ordinary Kotlin class that can be instantiated independently.

Spring will manage its lifecycle after it is registered as a bean.

---

## GreetingService

`GreetingService` provides the application's greeting operation.

It depends on `GreetingFormatter` to format greeting messages.

```kotlin
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    fun greet(name: String): String {
        return greetingFormatter.format(name)
    }
}
```

The constructor declares `GreetingFormatter` as a dependency.

This is an example of constructor-based dependency injection.

Rather than creating its own formatter, `GreetingService` receives the formatter through its constructor.

Conceptually:

```text
GreetingService
       │
       ▼
GreetingFormatter
       │
       ▼
Formatted Greeting
```

This keeps the service focused on its responsibility while delegating message formatting to another class.

---

## Kotlin Configuration with `@Configuration`

Spring's `@Configuration` annotation identifies a class as a source of bean definitions.

In this example, `AppConfig` defines the application's beans.

```kotlin
@Configuration(proxyBeanMethods = false)
class AppConfig {

    @Bean
    fun greetingFormatter(): GreetingFormatter = GreetingFormatter()

    @Bean
    fun greetingService(greetingFormatter: GreetingFormatter): GreetingService = GreetingService(greetingFormatter)
}
```

### `@Configuration`

The `@Configuration` annotation marks `AppConfig` as a configuration class.

Spring processes this class to discover its bean definitions.

The configuration class itself is written in Kotlin, but Spring handles it using the same configuration infrastructure used for Java configuration.

### `proxyBeanMethods = false`

The configuration uses:

```kotlin
@Configuration(proxyBeanMethods = false)
```

This disables inter-bean method interception through a configuration class proxy.

It is appropriate here because bean dependencies are expressed through method parameters rather than by directly invoking one `@Bean` method from another.

This avoids the need for full configuration class proxying.

### `@Bean`

The `@Bean` annotation identifies a method whose return value should be registered as a Spring bean.

The first method:

```kotlin
@Bean
fun greetingFormatter(): GreetingFormatter = GreetingFormatter()
```

creates a `GreetingFormatter` bean.

The second method:

```kotlin
@Bean
fun greetingService(greetingFormatter: GreetingFormatter): GreetingService = GreetingService(greetingFormatter)
```

creates a `GreetingService` bean.

Spring resolves the `GreetingFormatter` parameter from the application context and supplies it when invoking the factory method.

This demonstrates dependency injection directly through a `@Bean` method parameter.

---

## Understanding Bean Registration

When Spring processes `AppConfig`, it discovers two bean definitions.

| Bean Name           | Bean Type           |
|---------------------|---------------------|
| `greetingFormatter` | `GreetingFormatter` |
| `greetingService`   | `GreetingService`   |

By default, Spring uses the `@Bean` method name as the bean name.

For example:

```kotlin
@Bean
fun greetingFormatter(): GreetingFormatter = GreetingFormatter()
```

registers a bean named `greetingFormatter`.

Similarly:

```kotlin
@Bean
fun greetingService(greetingFormatter: GreetingFormatter): GreetingService = GreetingService(greetingFormatter)
```

registers a bean named `greetingService`.

These beans can be retrieved from the application context by name or by type.

---

## Dependency Injection Through `@Bean` Method Parameters

One important feature demonstrated by this example is dependency injection through configuration method parameters.

Consider:

```kotlin
@Bean
fun greetingService(greetingFormatter: GreetingFormatter): GreetingService = GreetingService(greetingFormatter)
```

The `greetingService` bean requires a `GreetingFormatter`.

Spring automatically resolves the method parameter using the beans registered in the application context.

The dependency relationship looks like:

```text
AppConfig
   │
   ├── greetingFormatter()
   │        │
   │        ▼
   │   GreetingFormatter
   │
   └── greetingService(greetingFormatter)
            │
            ▼
       GreetingService
            │
            ▼
       GreetingFormatter
```

This approach makes dependencies explicit and avoids manually looking up beans inside configuration methods.

It also works naturally with Kotlin constructor-based dependency injection.

---

## Default Singleton Bean Scope

Spring beans are singleton-scoped by default.

This means Spring creates one bean instance per bean definition within an application context and reuses that instance whenever the bean is requested.

For example:

```kotlin
val first = context.getBean(GreetingFormatter::class.java)
val second = context.getBean(GreetingFormatter::class.java)

assertThat(first).isSameAs(second)
```

Both references point to the same `GreetingFormatter` instance.

The same applies to `GreetingService`.

Conceptually:

```text
ApplicationContext
       │
       ├── GreetingFormatter Bean
       │          │
       │          └── Same Instance
       │
       └── GreetingService Bean
                  │
                  └── Same Instance
```

Singleton scope is the default, so this example does not need to declare it explicitly.

---

## Creating the Application Context

The example uses `AnnotationConfigApplicationContext` to bootstrap Spring.

```kotlin
val context = AnnotationConfigApplicationContext(AppConfig::class.java)
```

`AnnotationConfigApplicationContext` is an application context implementation that supports annotation-based configuration.

Passing `AppConfig::class.java` registers the configuration class and refreshes the context.

Spring then:

1. Processes the configuration class.
2. Discovers the `@Bean` methods.
3. Registers the bean definitions.
4. Creates the required singleton beans.
5. Resolves dependencies between beans.

The application can then retrieve and use the registered beans.

This demonstrates Spring configuration without requiring a Spring Boot application.

---

## Managing the Application Context with Kotlin `use`

The application context is a resource that should be closed when it is no longer needed.

Kotlin provides the `use` function to manage resources that implement `AutoCloseable`.

The example uses:

```kotlin
fun main() {
    val context = AnnotationConfigApplicationContext(AppConfig::class.java)

    context.use { context -> val greetingService = context.getBean(GreetingService::class.java)

        println(greetingService.greet("Moses"))
    }
}
```

The `use` function ensures that the application context is closed after the block finishes, including when an exception occurs.

This is an idiomatic Kotlin alternative to manually calling `close()` inside a `finally` block.

It also demonstrates how Kotlin language features can simplify resource management when working with Spring APIs.

---

## Running the Example

From the repository root:

```bash
mvn -pl 12-kotlin/kotlin-configuration compile
```

Run the example using the Kotlin Maven plugin:

```bash
mvn -pl 12-kotlin/kotlin-configuration kotlin:exec \
    -Dkotlin.compiler.daemon=false \
    -Dmain.class=com.springbyexample.v2.kotlinconfiguration.MainKt
```

Alternatively, execute the `main` function from your IDE.

Expected output:

```text
Hello, Moses!
```

---

## Testing Spring Configuration

The example uses JUnit Jupiter and AssertJ to test the application configuration.

The tests create an `AnnotationConfigApplicationContext` using `AppConfig` and verify the registered beans and their behavior.

### Bean Registration

The tests verify that Spring registers both expected beans:

```kotlin
assertThat(context.containsBean("greetingFormatter")).isTrue()
assertThat(context.containsBean("greetingService")).isTrue()
```

### Retrieving Beans by Type

Beans can be retrieved by their class:

```kotlin
val formatter = context.getBean(GreetingFormatter::class.java)
val service = context.getBean(GreetingService::class.java)
```

The tests verify that both beans can be retrieved successfully.

### Dependency Injection

The service test verifies that Spring injects the formatter into `GreetingService`.

```kotlin
val service = context.getBean(GreetingService::class.java)

assertThat(service.greet("Moses")).isEqualTo("Hello, Moses!")
```

The expected greeting confirms that the service can use its injected formatter.

### Singleton Scope

The tests retrieve each bean twice and verify that both references point to the same instance.

```kotlin
val first = context.getBean(GreetingService::class.java)
val second = context.getBean(GreetingService::class.java)

assertThat(first).isSameAs(second)
```

This verifies Spring's default singleton bean scope.

### Application Context Cleanup

The tests use a helper function that manages the application context:

```kotlin
private fun withContext(test: (AnnotationConfigApplicationContext) -> Unit) {
    AnnotationConfigApplicationContext(AppConfig::class.java).use { context -> test(context)
    }
}
```

Each test receives a freshly created application context.

The context is automatically closed after the test finishes, helping prevent resource leaks.

---

## Spring Configuration in Java vs Kotlin

Spring's configuration annotations and underlying container work the same way whether the configuration class is written in Java or Kotlin.

A Java configuration method:

```java
@Bean
public GreetingService greetingService(GreetingFormatter greetingFormatter) {
    return new GreetingService(greetingFormatter);
}
```

The equivalent Kotlin configuration method:

```kotlin
@Bean
fun greetingService(greetingFormatter: GreetingFormatter): GreetingService = GreetingService(greetingFormatter)
```

The differences are primarily language syntax.

Kotlin provides concise function declarations, type inference, and expression bodies while retaining compatibility with Spring's Java-based configuration infrastructure.

---

## Why Use Kotlin for Spring Configuration?

Kotlin offers several language features that work naturally with Spring configuration:

- Concise function declarations.
- Constructor-based dependency injection.
- Null-safety features.
- Type inference.
- Expression-bodied functions.
- Interoperability with Java libraries.

These features allow developers to write Spring configuration with less boilerplate while continuing to use familiar Spring concepts.

---

## Running the Tests

Run the tests from the module:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-configuration test
```

To build the module and its required reactor dependencies:

```bash
mvn -pl 12-kotlin/kotlin-configuration -am clean test
```

---

## Key Takeaways

- Kotlin can be used to write Spring Java-based configuration.
- `@Configuration` identifies a class containing Spring bean definitions.
- `@Bean` registers objects returned by configuration methods.
- Spring resolves `@Bean` method parameters from the application context.
- Constructor-based dependency injection works naturally with Kotlin.
- Spring beans are singleton-scoped by default.
- `AnnotationConfigApplicationContext` can bootstrap Spring without Spring Boot.
- Kotlin's `use` function provides convenient application context cleanup.
- Spring's configuration infrastructure works consistently across Java and Kotlin.
- Spring configuration can be tested using JUnit Jupiter and AssertJ.

---

## Next Example

The next example will explore **Dependency Injection with Kotlin**, including constructor injection, dependency resolution, and how Kotlin classes integrate with Spring's dependency injection infrastructure.
