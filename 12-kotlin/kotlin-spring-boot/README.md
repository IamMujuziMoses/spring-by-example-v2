# Kotlin and Spring Boot

This example demonstrates how to build a **Spring Boot application using Kotlin**.

It focuses on integrating Kotlin with the Spring Boot application model, defining Spring-managed components, using constructor injection, exposing REST endpoints, and testing HTTP requests with Spring Boot's testing support.

## What This Example Demonstrates

- Creating a Spring Boot application using Kotlin.
- Using `@SpringBootApplication` to configure the application.
- Starting a Spring Boot application with `runApplication`.
- Defining Spring-managed components using `@Component` and `@Service`.
- Constructor injection in Kotlin.
- Building REST endpoints using `@RestController`.
- Mapping HTTP requests using `@GetMapping` and `@RequestMapping`.
- Handling request parameters with `@RequestParam`.
- Providing default values for request parameters.
- Testing REST endpoints using `@SpringBootTest` and `MockMvc`.
- Using Kotlin's concise syntax when developing Spring applications.

---

## Kotlin and Spring Boot

Kotlin is a statically typed programming language that runs on the Java Virtual Machine (JVM).

Spring Boot supports Kotlin, allowing developers to build Spring applications using Kotlin language features while continuing to use the Spring ecosystem.

Kotlin integrates with Spring through its JVM compatibility and Spring's support for Kotlin-specific language features.

A typical Kotlin Spring Boot application follows the same architectural principles as a Java Spring Boot application:

```text
Spring Boot Application
         │
         ▼
    Controller
         │
         ▼
      Service
         │
         ▼
    Component
```

The main difference is that the application code is written using Kotlin syntax and language features.

---

## Project Structure

### Main Application

`KotlinSpringBootApplication.kt` is the entry point of the application.

### Controller

`GreetingController.kt` exposes the HTTP endpoint.

### Service

`GreetingService.kt` contains the greeting operation and delegates message formatting to the formatter.

### Component

`GreetingFormatter.kt` formats the greeting message.

### Tests

`GreetingControllerTest.kt` verifies the application context and HTTP endpoint behavior.

---

## Creating a Spring Boot Application with Kotlin

The application uses `@SpringBootApplication`:

```kotlin
@SpringBootApplication(proxyBeanMethods = false)
class KotlinSpringBootApplication
```

`@SpringBootApplication` combines three important Spring annotations:

- `@SpringBootConfiguration`: Identifies the class as a source of Spring Boot configuration.
- `@EnableAutoConfiguration`: Enables Spring Boot's auto-configuration mechanism.
- `@ComponentScan`: Enables component scanning from the package containing the application class and its subpackages.

The `proxyBeanMethods = false` attribute disables inter-bean method proxying for the configuration class.

This is appropriate here because the application class does not declare interdependent `@Bean` methods.

Unlike a Java application, Kotlin allows the application entry point to be declared as a top-level function:

```kotlin
fun main(args: Array<String>) {
    runApplication<KotlinSpringBootApplication>(*args)
}
```

The `runApplication` function is a Kotlin-friendly alternative to calling `SpringApplication.run(...)`.

It starts the Spring Boot application and returns the application context.

The `*` operator is the spread operator. It passes the elements of the `args` array as individual arguments.

This provides a concise application entry point without requiring a companion object or a static `main` method inside the application class.

---

## Spring-Managed Components

The example defines two Spring-managed components:

- `GreetingFormatter`
- `GreetingService`

### `@Component`

`GreetingFormatter` uses `@Component`:

```kotlin
@Component
class GreetingFormatter {
    
    fun format(name: String): String {
        return "Hello, $name! Welcome to Kotlin and Spring Boot."
    }
}
```

`@Component` identifies the class as a Spring-managed component.

During component scanning, Spring discovers the class and registers it as a bean in the application context.

The `format` function uses Kotlin string templates:

```kotlin
"Hello, $name! Welcome to Kotlin and Spring Boot."
```

The `$name` expression is replaced with the value of the `name` variable.

This is Kotlin's concise alternative to Java string concatenation or `String.format`.

### `@Service`

`GreetingService` uses `@Service`:

```kotlin
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {
    
    fun greet(name: String): String {
        return greetingFormatter.format(name)
    }
}
```

`@Service` identifies the class as a service-layer component.

The service receives `GreetingFormatter` through its primary constructor.

Spring automatically resolves the dependency and supplies the corresponding bean.

---

## Constructor Injection in Kotlin

The example uses constructor injection:

```kotlin
class GreetingService(private val greetingFormatter: GreetingFormatter)
```

Kotlin allows constructor parameters to be declared directly in the class declaration.

The `private val` declaration creates a private, read-only property initialized from the constructor argument.

Spring supports constructor injection without requiring an explicit `@Autowired` annotation when a class has a single constructor.

This approach provides several benefits:

- Dependencies are explicit.
- Required dependencies are provided when the object is created.
- Properties can be immutable through `val`.
- Classes are easier to instantiate and test.
- There is no need for field injection.

The dependency relationship is:

```text
GreetingController
        │
        ▼
   GreetingService
        │
        ▼
  GreetingFormatter
```

Spring manages the creation and injection of these objects.

---

## Exposing REST Endpoints

`GreetingController` exposes a REST endpoint:

```kotlin
@RestController
@RequestMapping("/api/kotlin/spring-boot")
class GreetingController(private val greetingService: GreetingService) {

    @GetMapping("/greeting")
    fun greet(@RequestParam(defaultValue = "World") name: String): String {
        return greetingService.greet(name)
    }
}
```

### `@RestController`

`@RestController` identifies the class as a REST controller.

It combines `@Controller` and `@ResponseBody`.

The return value of the handler method is written directly to the HTTP response body.

### `@RequestMapping`

`@RequestMapping` defines the base URL for the controller:

```kotlin
@RequestMapping("/api/kotlin/spring-boot")
```

All request mappings declared within the controller are relative to this path.

### `@GetMapping`

`@GetMapping` maps HTTP GET requests to the handler method:

```kotlin
@GetMapping("/greeting")
```

The complete endpoint is:

```text
GET /api/kotlin/spring-boot/greeting
```

### `@RequestParam`

`@RequestParam` binds a query parameter to the Kotlin function argument:

```kotlin
@RequestParam(defaultValue = "World") name: String
```

The `name` parameter is optional because a default value is provided.

When a client supplies a name, the application uses that value.

When the parameter is omitted, Spring uses `World`.

For example:

```text
/api/kotlin/spring-boot/greeting?name=Moses
```

The controller passes the resolved name to `GreetingService`.

---

## Request Processing Flow

When a client sends a request to the greeting endpoint, the request passes through the controller, service, and formatter.

```text
HTTP GET Request
       │
       ▼
GreetingController
       │
       ▼
GreetingService
       │
       ▼
GreetingFormatter
       │
       ▼
Formatted Greeting
       │
       ▼
HTTP Response
```

For example:

```text
GET /api/kotlin/spring-boot/greeting?name=Moses
```

The controller receives `Moses` and delegates the operation to the service.

The service calls the formatter, which produces:

```text
Hello, Moses! Welcome to Kotlin and Spring Boot.
```

The resulting string is returned as the HTTP response body.

---

## Kotlin Features Used in the Example

This example uses several Kotlin language features that make Spring application development concise.

### Primary Constructors

Dependencies are declared directly in the class declaration:

```kotlin
class GreetingService(
    private val greetingFormatter: GreetingFormatter
)
```

### Read-Only Properties

The `val` keyword declares a read-only property:

```kotlin
private val greetingFormatter: GreetingFormatter
```

This prevents reassignment after initialization.

### String Templates

Kotlin supports embedding expressions directly in strings:

```kotlin
"Hello, $name!"
```

### Top-Level Functions

Kotlin allows functions to exist outside classes:

```kotlin
fun main(args: Array<String>) {
    runApplication<KotlinSpringBootApplication>(*args)
}
```

These features reduce boilerplate while remaining fully compatible with Spring's programming model.

---

## Testing the Application

The example uses Spring Boot's testing support and `MockMvc`.

`@SpringBootTest` loads the application context for integration testing.

`@AutoConfigureMockMvc` configures `MockMvc`, allowing HTTP requests to be performed without starting a real HTTP server.

The test class injects `MockMvc`:

```kotlin
@SpringBootTest
@AutoConfigureMockMvc
class GreetingControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc
}
```

### Why `lateinit`?

Kotlin properties must normally be initialized when declared or through a constructor.

However, Spring injects `MockMvc` after creating the test instance.

The `lateinit` modifier allows a non-null property to be initialized later.

It is useful for dependency injection in tests where constructor injection is not being used.

### Application Context Test

The example verifies that the application context loads successfully:

```kotlin
@Test
fun shouldLoadApplicationContext() {
    assertThat(mockMvc).isNotNull()
}
```

This provides a basic check that the application and its test infrastructure have been initialized.

### Testing a Greeting with a Provided Name

The test supplies a query parameter:

```kotlin
mockMvc.get("/api/kotlin/spring-boot/greeting") {
    param("name", "Moses") }.andExpect {
    status { isOk() }
    content {
        string("Hello, Moses! Welcome to Kotlin and Spring Boot.")
    }
}
```

The test verifies that:

- The endpoint returns HTTP `200 OK`.
- The supplied query parameter is processed.
- The expected greeting is returned.

### Testing the Default Greeting

The example also verifies the behavior when the query parameter is omitted:

```kotlin
mockMvc.get("/api/kotlin/spring-boot/greeting")
    .andExpect {
        status { isOk() }
        content {
            string("Hello, World! Welcome to Kotlin and Spring Boot.")
        }
    }
```

This confirms that Spring applies the `defaultValue` configured in `@RequestParam`.

---

## Running the Example

From the repository root:

```bash
mvn -pl 12-kotlin/kotlin-spring-boot spring-boot:run
```

The application starts on the default port `8080`.

### Request with a Name

```bash
curl "http://localhost:8080/api/kotlin/spring-boot/greeting?name=Moses"
```

Expected response:

```text
Hello, Moses! Welcome to Kotlin and Spring Boot.
```

### Request without a Name

```bash
curl "http://localhost:8080/api/kotlin/spring-boot/greeting"
```

Expected response:

```text
Hello, World! Welcome to Kotlin and Spring Boot.
```

---

## Running the Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-spring-boot test
```

To clean and test the module together with its required Maven projects:

```bash
mvn -pl 12-kotlin/kotlin-spring-boot -am clean test
```

---

## Key Takeaways

- Kotlin is fully compatible with the Spring Framework and Spring Boot.
- `@SpringBootApplication` configures the main Spring Boot application.
- `runApplication` provides a Kotlin-friendly application entry point.
- `@Component` and `@Service` register application classes as Spring-managed beans.
- Kotlin primary constructors work naturally with Spring constructor injection.
- `val` supports immutable dependency properties.
- `@RestController` and `@GetMapping` expose HTTP endpoints.
- `@RequestParam` binds query parameters and supports default values.
- Kotlin string templates provide concise string interpolation.
- `MockMvc` allows REST endpoints to be tested without starting a real HTTP server.
- Kotlin can be used with familiar Spring application architecture and programming models.

---

## Next Example

The next example will explore **Kotlin Testing**, including writing unit tests for Kotlin classes, testing Spring-managed components, and using Spring Boot's testing support with Kotlin.
