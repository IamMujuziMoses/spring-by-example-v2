# Kotlin Dependency Injection

This example demonstrates **dependency injection in Spring using Kotlin**.

It focuses on how Spring discovers application components, registers them as beans, resolves their dependencies, and injects those dependencies through Kotlin primary constructors.

The example uses component scanning and constructor-based dependency injection to assemble a small notification application without requiring Spring Boot.

## What This Example Demonstrates

- What dependency injection means in Spring.
- Inversion of Control (IoC).
- Spring-managed beans.
- Component scanning with `@ComponentScan`.
- The `@Component` annotation.
- The `@Repository` annotation.
- The `@Service` annotation.
- Constructor-based dependency injection in Kotlin.
- Kotlin primary constructors as dependency declarations.
- Automatic dependency resolution by Spring.
- The relationship between components and their dependencies.
- Retrieving beans from `AnnotationConfigApplicationContext`.
- Managing the application context with Kotlin's `use` function.
- Testing dependency injection with JUnit Jupiter and AssertJ.

---

## What Is Dependency Injection?

Dependency Injection (DI) is a design technique in which an object receives the dependencies it needs from an external source instead of creating those dependencies itself.

For example, consider a notification service that needs a formatter and a repository.

Without dependency injection, the service might create its dependencies internally:

```kotlin
class NotificationService {

    private val notificationFormatter = NotificationFormatter()
    
    private val notificationRepository = NotificationRepository()

    fun send(recipient: String, message: String): String {
        val notification = notificationFormatter.format(recipient, message)

        notificationRepository.save(notification)

        return notification
    }
}
```

This approach tightly couples the service to the concrete implementations of its dependencies.

With dependency injection, the dependencies are provided through the constructor:

```kotlin
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository
)
```

The service no longer creates its dependencies. Spring is responsible for creating the required objects and supplying them when constructing the service.

Conceptually:

```text
Application
    │
    ▼
Spring Container
    │
    ├── Creates NotificationFormatter
    │
    ├── Creates NotificationRepository
    │
    └── Creates NotificationService
             │
             ├── NotificationFormatter
             │
             └── NotificationRepository
```

This makes dependencies explicit and allows the application to delegate object creation and dependency management to Spring.

---

## Inversion of Control (IoC)

Inversion of Control is the broader principle behind dependency injection.

Traditionally, application code controls object creation and determines how objects depend on one another.

With IoC, that responsibility is transferred to a framework or container.

In Spring, the IoC container manages application objects, commonly referred to as beans.

The container is responsible for:

- Creating beans.
- Configuring beans.
- Resolving dependencies.
- Injecting dependencies.
- Managing bean lifecycles.

Dependency injection is one way Spring implements Inversion of Control.

The relationship can be summarized as:

```text
Inversion of Control
        │
        ▼
Spring IoC Container
        │
        ▼
Dependency Injection
        │
        ▼
Application Components
```

---

## Project Structure

The example separates component responsibilities:

| Class                     | Responsibility                                                 |
|---------------------------|----------------------------------------------------------------|
| `NotificationFormatter`   | Formats notification messages.                                 |
| `NotificationRepository`  | Stores notification messages.                                  |
| `NotificationService`     | Coordinates notification formatting and storage.               |
| `AppConfig`               | Configures component scanning.                                 |
| `Main`                    | Starts the application and retrieves the notification service. |
| `NotificationServiceTest` | Tests component registration and dependency injection.         |

---

## Spring-Managed Components

Spring manages application objects as beans.

A bean is an object instantiated, assembled, and managed by the Spring IoC container.

Spring provides stereotype annotations that identify classes as candidates for component scanning.

This example uses three of them:

- `@Component`
- `@Repository`
- `@Service`

These annotations are specializations of Spring's `@Component` annotation.

They allow Spring to discover application classes and register them as beans.

---

## NotificationFormatter

`NotificationFormatter` is responsible for formatting notification messages.

```kotlin
@Component
class NotificationFormatter {

    fun format(recipient: String, message: String): String {
        return "Notification for $recipient: $message"
    }
}
```

The `@Component` annotation marks this class as a Spring-managed component.

During component scanning, Spring discovers the class and registers it as a bean.

The formatter does not need to know anything about the service or repository that uses it.

For example:

```kotlin
val formatter = NotificationFormatter()

println(formatter.format("Moses", "Welcome!"))
```

Output:

```text
Notification for Moses: Welcome!
```

Although the class can be instantiated directly, the application relies on Spring to create and manage its instance.

---

## NotificationRepository

`NotificationRepository` is responsible for storing notification messages.

```kotlin
@Repository
class NotificationRepository {

    private val notifications = mutableListOf<String>()

    fun save(notification: String) {
        notifications.add(notification)
    }

    fun findAll(): List<String> = notifications.toList()
}
```

The `@Repository` annotation identifies the class as a repository component.

Spring discovers it during component scanning and registers it as a bean.

The example uses an in-memory mutable collection to keep the focus on dependency injection.

The `findAll()` method returns a copy of the stored notifications rather than exposing the internal mutable collection.

For example:

```kotlin
repository.save("Notification message")

println(repository.findAll())
```

Output:

```text
[Notification message]
```

In a real application, a repository might interact with a database or another persistence mechanism.

---

## NotificationService

`NotificationService` coordinates the notification workflow.

It uses `NotificationFormatter` to format messages and `NotificationRepository` to store them.

```kotlin
@Service
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository) {

    fun send(recipient: String, message: String): String {
        val notification = notificationFormatter.format(recipient, message)

        notificationRepository.save(notification)

        return notification
    }

    fun getNotifications(): List<String> {
        return notificationRepository.findAll()
    }
}
```

The `@Service` annotation identifies the class as a service component.

Spring discovers it and registers it as a bean.

The most important part of this class is its primary constructor:

```kotlin
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository)
```

The constructor explicitly declares the dependencies required by the service.

Spring resolves these dependencies from the application context and supplies them when creating the `NotificationService` bean.

The service does not instantiate either dependency itself.

This is constructor-based dependency injection.

---

## Constructor-Based Dependency Injection

Constructor injection supplies an object's dependencies through its constructor.

In Kotlin, primary constructors provide a concise way to declare these dependencies.

Consider:

```kotlin
@Service
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository)
```

Spring identifies the constructor parameters and resolves their corresponding beans.

Since each dependency is declared as a constructor parameter, the service cannot be constructed without the required dependencies.

The `private val` declarations also make the dependencies immutable references after construction.

Conceptually:

```text
Spring Container
       │
       ├── NotificationFormatter
       │
       ├── NotificationRepository
       │
       ▼
NotificationService Constructor
       │
       ├── notificationFormatter
       │
       └── notificationRepository
```

Spring supplies the dependencies when creating the service.

### Why Constructor Injection?

Constructor injection is generally recommended for mandatory dependencies.

It provides several benefits:

- Makes required dependencies explicit.
- Prevents an object from being created without its mandatory dependencies.
- Supports immutable dependency references.
- Makes unit testing easier.
- Reduces coupling between object creation and business logic.
- Avoids reflection-based field injection.

Kotlin's primary constructors make this approach especially concise.

---

## Component Scanning

Spring needs to discover the application components before it can register and inject them.

The example uses `@ComponentScan` in `AppConfig`.

```kotlin
@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackageClasses = [NotificationService::class])
class AppConfig
```

### `@Configuration`

The `@Configuration` annotation identifies the class as a source of Spring configuration metadata.

Spring processes this class when creating the application context.

### `@ComponentScan`

The `@ComponentScan` annotation instructs Spring to scan a package for classes annotated with component stereotypes.

This example uses:

```kotlin
@ComponentScan(basePackageClasses = [NotificationService::class])
```

Using `basePackageClasses` tells Spring to scan the package containing `NotificationService`.

Because all the example components belong to the same package, Spring discovers:

- `NotificationFormatter`
- `NotificationRepository`
- `NotificationService`

They are then registered as beans.

Using a class reference instead of a package-name string avoids hardcoding the package name.

### `proxyBeanMethods = false`

The configuration class uses:

```kotlin
@Configuration(proxyBeanMethods = false)
```

This disables full configuration class proxying.

The example only uses the configuration class for component scanning and does not rely on intercepted calls between `@Bean` methods.

---

## Understanding the Component Annotations

The example uses three stereotype annotations.

### `@Component`

```kotlin
@Component
class NotificationFormatter
```

`@Component` is the general-purpose stereotype for a Spring-managed component.

It is suitable for classes that do not belong to a more specific application layer.

### `@Repository`

```kotlin
@Repository
class NotificationRepository
```

`@Repository` identifies persistence-related components.

It also participates in Spring's persistence exception translation infrastructure when the relevant infrastructure is configured.

### `@Service`

```kotlin
@Service
class NotificationService
```

`@Service` identifies service-layer components that contain application or business logic.

### Relationship Between the Annotations

The three annotations are specializations of `@Component`.

Conceptually:

```text
          @Component
               │
       ┌───────┼────────┐
       │       │        │
       ▼       ▼        ▼
  @Repository @Service @Component
```

They all make classes eligible for component scanning, while communicating their intended responsibilities.

---

## Dependency Resolution

When Spring creates `NotificationService`, it needs two dependencies:

```kotlin
NotificationFormatter
NotificationRepository
```

Spring searches the application context for matching beans and supplies them to the constructor.

The dependency graph is:

```text
              AppConfig
                  │
                  ▼
           Component Scanning
                  │
          ┌───────┼────────┐
          │       │        │
          ▼       ▼        ▼
     Formatter Repository Service
          │       │        │
          └───────┴────────┘
                  │
                  ▼
       Constructor Dependencies
                  │
                  ▼
       NotificationService
```

The service depends on the formatter and repository, but neither dependency needs to know about the service.

This keeps responsibilities separated.

### What Happens If a Dependency Is Missing?

If Spring cannot find a suitable bean for a required constructor parameter, it cannot create the dependent bean.

For example, if `NotificationFormatter` is not registered, Spring cannot construct `NotificationService`.

The application context will fail during initialization with a dependency-resolution error.

This is useful because missing mandatory dependencies are detected during application startup rather than being discovered later when a method is invoked.

---

## Component Scanning vs Explicit Bean Registration

The previous Kotlin Configuration example demonstrated explicit bean registration using `@Bean`.

This example uses component scanning instead.

### Explicit Bean Registration

```kotlin
@Configuration(proxyBeanMethods = false)
class AppConfig {

    @Bean
    fun notificationFormatter(): NotificationFormatter =
        NotificationFormatter()

    @Bean
    fun notificationRepository(): NotificationRepository =
        NotificationRepository()

    @Bean
    fun notificationService(notificationFormatter: NotificationFormatter, notificationRepository: NotificationRepository
    ): NotificationService = NotificationService(notificationFormatter, notificationRepository)
}
```

Here, the configuration class explicitly defines the beans.

### Component Scanning

```kotlin
@Component
class NotificationFormatter

@Repository
class NotificationRepository

@Service
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository)
```

Here, Spring discovers the classes automatically through component scanning.

### Comparison

| Approach      | How Beans Are Registered                       |
|---------------|------------------------------------------------|
| `@Bean`       | Explicitly declared in a configuration method. |
| `@Component`  | Discovered through component scanning.         |
| `@Service`    | Discovered through component scanning.         |
| `@Repository` | Discovered through component scanning.         |

Both approaches are supported by Spring.

Component scanning is convenient for application-owned components, while explicit bean registration is useful when configuring third-party classes or when object creation requires custom logic.

---

## Creating the Application Context

The example uses `AnnotationConfigApplicationContext` to bootstrap Spring.

```kotlin
AnnotationConfigApplicationContext(AppConfig::class.java).use { context ->
    val notificationService = context.getBean(NotificationService::class.java)
}
```

`AnnotationConfigApplicationContext` is a Spring application context implementation that supports annotation-based configuration.

When the context is created with `AppConfig`, Spring:

1. Registers the configuration class.
2. Processes component scanning.
3. Discovers the annotated application components.
4. Registers their bean definitions.
5. Creates the required singleton beans.
6. Resolves constructor dependencies.
7. Makes the beans available for retrieval.

The application can then retrieve the `NotificationService` bean.

This demonstrates dependency injection without requiring Spring Boot.

---

## Managing the Application Context with Kotlin `use`

The application context implements `AutoCloseable` and should be closed when it is no longer needed.

Kotlin's `use` function provides automatic resource management.

```kotlin
AnnotationConfigApplicationContext(AppConfig::class.java).use { context ->
    val notificationService = context.getBean(NotificationService::class.java)

    println(notificationService.send("Moses", "Welcome!"))
}
```

The context is closed automatically when execution leaves the `use` block, including when an exception occurs.

This is an idiomatic Kotlin alternative to manually closing the application context in a `finally` block.

---

## Running the Example

From the repository root, compile the module:

```bash
mvn -pl 12-kotlin/kotlin-dependency-injection compile
```

Run the application using:

```bash
mvn -pl 12-kotlin/kotlin-dependency-injection kotlin:exec \
    -Dkotlin.compiler.daemon=false \
    -Dmain.class=com.springbyexample.v2.kotlinkedependencyinjection.MainKt
```

Expected output:

```text
Notification for Moses: Welcome to Kotlin Dependency Injection!
Stored notifications:
Notification for Moses: Welcome to Kotlin Dependency Injection!
```

---

## Testing Dependency Injection

The example uses JUnit Jupiter and AssertJ to test component discovery, bean registration, dependency injection, and application behavior.

The tests create an application context using `AppConfig` and retrieve the required beans.

### Component Registration

The tests verify that Spring discovers and registers all three components:

```kotlin
assertThat(context.containsBean("notificationFormatter")).isTrue()
assertThat(context.containsBean("notificationRepository")).isTrue()
assertThat(context.containsBean("notificationService")).isTrue()
```

This confirms that component scanning is configured correctly.

### Bean Retrieval

The service can be retrieved by its type:

```kotlin
val service = context.getBean(NotificationService::class.java)

assertThat(service).isNotNull()
```

Spring returns the managed instance from the application context.

### Constructor Dependency Injection

The most important test verifies that the service can use both of its dependencies.

```kotlin
val service = context.getBean(NotificationService::class.java)
val notification = service.send("Moses", "Welcome!")

assertThat(notification).isEqualTo("Notification for Moses: Welcome!")
assertThat(service.getNotifications()).containsExactly(notification)
```

The test retrieves only `NotificationService`.

It does not manually instantiate `NotificationFormatter` or `NotificationRepository`.

The successful operation demonstrates that Spring resolved and injected both dependencies.

### Message Formatting

The formatter is tested independently:

```kotlin
val formatter = context.getBean(NotificationFormatter::class.java)

assertThat(formatter.format("Sarah", "Hello!")).isEqualTo("Notification for Sarah: Hello!")
```

### Repository Storage

The repository is tested independently:

```kotlin
val repository = context.getBean(NotificationRepository::class.java)

repository.save("Notification message")

assertThat(repository.findAll()).containsExactly("Notification message")
```

### Empty Notification Collection

A newly created application context provides a new repository instance with no previously stored notifications.

The test verifies that the service initially returns an empty collection:

```kotlin
val service = context.getBean(NotificationService::class.java)

assertThat(service.getNotifications()).isEmpty()
```

### Application Context Cleanup

The tests use a helper function:

```kotlin
private fun withContext(test: (AnnotationConfigApplicationContext) -> Unit) {
    AnnotationConfigApplicationContext(AppConfig::class.java).use { context -> test(context)
    }
}
```

Each test receives a freshly created application context.

The context is automatically closed after the test finishes.

This keeps the tests independent and ensures that resources are released.

---

## Dependency Injection Flow

The complete example can be summarized as follows:

```text
Application Startup
        │
        ▼
AnnotationConfigApplicationContext
        │
        ▼
AppConfig
        │
        ▼
Component Scanning
        │
        ├── NotificationFormatter
        │
        ├── NotificationRepository
        │
        └── NotificationService
                  │
                  ▼
          Constructor Injection
                  │
           ┌──────┴──────┐
           ▼             ▼
       Formatter     Repository
           │             │
           └──────┬──────┘
                  ▼
          NotificationService
                  │
                  ▼
          Send Notification
                  │
          ┌───────┴────────┐
          ▼                ▼
    Format Message    Store Message
          │                │
          └───────┬────────┘
                  ▼
          Return Notification
```

---

## Why Constructor Injection Is Preferred

Spring supports multiple dependency injection approaches, including:

- Constructor injection.
- Setter injection.
- Field injection.

This example focuses on constructor injection because it is generally the preferred approach for required dependencies.

### Constructor Injection

```kotlin
@Service
class NotificationService(private val notificationFormatter: NotificationFormatter)
```

Dependencies are provided when the object is constructed.

### Setter Injection

Setter injection supplies dependencies through setter methods after object construction.

It can be useful for optional dependencies, but it allows the object to exist before all dependencies have been supplied.

### Field Injection

Field injection places dependencies directly into fields, typically using `@Autowired`.

Although supported by Spring, it is generally discouraged because dependencies are less explicit and the class is harder to instantiate independently in tests.

### Comparison

| Injection Type | How Dependencies Are Supplied   |
|----------------|---------------------------------|
| Constructor    | Through the constructor.        |
| Setter         | Through setter methods.         |
| Field          | Directly into fields by Spring. |

For mandatory dependencies, constructor injection provides the clearest dependency contract.

---

## Kotlin and Spring Dependency Injection

Kotlin works naturally with Spring's constructor injection model.

Its primary constructors allow dependencies to be declared concisely:

```kotlin
class NotificationService(private val notificationFormatter: NotificationFormatter,
    private val notificationRepository: NotificationRepository)
```

Several Kotlin features make this approach convenient:

- Primary constructors provide concise dependency declarations.
- `val` makes dependency references immutable.
- Null safety helps express whether dependencies can be absent.
- Constructor parameters make required dependencies explicit.
- Kotlin classes interoperate with Spring's Java-based infrastructure.

One important consideration is that Kotlin classes and methods are final by default.

Some Spring features that rely on class proxying, such as certain forms of method-based AOP or class-based proxying, may require classes and methods to be open. The Kotlin Spring compiler plugin can help with that when needed.

This example does not require proxy-based behavior for its components.

---

## Running the Tests

Run the tests from the module:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-dependency-injection test
```

To build the module and its required reactor dependencies:

```bash
mvn -pl 12-kotlin/kotlin-dependency-injection -am clean test
```

---

## Key Takeaways

- Dependency Injection allows objects to receive their dependencies instead of creating them.
- Inversion of Control transfers object management responsibilities to the Spring container.
- Spring-managed objects are called beans.
- `@Component`, `@Service`, and `@Repository` identify classes for component scanning.
- `@ComponentScan` enables automatic component discovery.
- Kotlin primary constructors provide a natural way to declare dependencies.
- Constructor injection makes mandatory dependencies explicit.
- Spring resolves dependencies and supplies them when creating beans.
- `AnnotationConfigApplicationContext` can bootstrap Spring without Spring Boot.
- Kotlin's `use` function provides automatic application context cleanup.
- JUnit Jupiter and AssertJ can verify component registration and dependency injection.

---

## Next Example

The next example will explore **Kotlin and Spring Boot**, including creating a Kotlin-based Spring Boot application, application startup, auto-configuration, and integrating Kotlin classes with Spring Boot.
