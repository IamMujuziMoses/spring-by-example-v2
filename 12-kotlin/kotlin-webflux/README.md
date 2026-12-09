# Kotlin with WebFlux

This example demonstrates how to build reactive web applications using **Kotlin, Spring WebFlux, and Kotlin Coroutines**.

It focuses on how Kotlin integrates with Spring WebFlux, how suspending functions support asynchronous request processing, how Kotlin Flow represents asynchronous streams of data, and how WebFlux exposes these operations through HTTP endpoints.

The example also demonstrates request validation, exception handling, JSON responses, and testing reactive endpoints using `WebTestClient`.

## What This Example Demonstrates

- What Spring WebFlux is and how it differs from Spring MVC.
- Integrating Kotlin with Spring WebFlux.
- Building reactive HTTP endpoints using Kotlin.
- Using Kotlin `suspend` functions in Spring WebFlux controllers and services.
- Using Kotlin Coroutines for asynchronous request processing.
- Using Kotlin `Flow` to represent asynchronous streams of data.
- Integrating Kotlin Coroutines with Project Reactor.
- Returning JSON responses from WebFlux controllers.
- Collecting a Kotlin `Flow` into a collection before returning an HTTP response.
- Constructor injection with Kotlin and Spring.
- Validating HTTP request parameters.
- Handling validation exceptions and returning HTTP `400 Bad Request`.
- Testing reactive endpoints using `WebTestClient`.

---

## What Is Spring WebFlux?

Spring WebFlux is Spring's reactive web framework for building asynchronous and non-blocking web applications.

Unlike traditional Spring MVC applications, which commonly use a thread-per-request execution model, Spring WebFlux supports non-blocking request processing through reactive programming.

WebFlux is built around Reactive Streams and supports two primary programming models:

- **Annotation-based controllers**, using annotations such as `@RestController`, `@GetMapping`, and `@RequestParam`.
- **Functional endpoints**, using routing functions and handler functions.

This example uses annotation-based controllers.

A simplified request flow looks like:

```text
HTTP Request
     │
     ▼
Spring WebFlux
     │
     ▼
DispatcherHandler
     │
     ▼
Controller
     │
     ▼
Service
     │
     ▼
HTTP Response
```

WebFlux supports reactive return types such as `Mono` and `Flux`, as well as Kotlin-specific asynchronous types such as `suspend` functions and `Flow`.

---

## Spring MVC vs Spring WebFlux

Spring MVC and Spring WebFlux are both Spring web frameworks, but they use different approaches to request processing.

| Feature                  | Spring MVC                     | Spring WebFlux                         |
|--------------------------|--------------------------------|----------------------------------------|
| Programming model        | Imperative                     | Reactive and asynchronous              |
| Typical execution model  | Thread per request             | Event-loop and non-blocking            |
| Reactive support         | Through supported integrations | Native                                 |
| Primary reactive types   | Not central to the framework   | `Mono` and `Flux`                      |
| Kotlin coroutine support | Supported                      | Supported                              |
| Typical use cases        | Traditional web applications   | Reactive and non-blocking applications |

Spring WebFlux is particularly useful when an application needs to handle many concurrent requests while avoiding unnecessary thread blocking.

However, reactive programming is not automatically faster or better for every application. The choice depends on the application's workload, architecture, and dependencies.

---

## Kotlin and Spring WebFlux

Kotlin provides language features that make asynchronous programming more convenient.

Spring WebFlux supports Kotlin Coroutines, allowing developers to write asynchronous code using familiar sequential programming syntax.

Two important Kotlin features used in this example are:

- `suspend` functions.
- `Flow`.

These provide Kotlin-oriented alternatives to working directly with Reactor's `Mono` and `Flux` types.

Conceptually:

| Kotlin        | Project Reactor |
|---------------|-----------------|
| `suspend fun` | `Mono<T>`       |
| `Flow<T>`     | `Flux<T>`       |

These are conceptual equivalents rather than exact one-to-one replacements. They have different APIs and semantics.

Spring WebFlux provides integration that allows Kotlin coroutine-based controller methods to participate in its reactive request-processing infrastructure.

---

## Kotlin Coroutines

Kotlin Coroutines provide a way to write asynchronous, non-blocking code using sequential-looking syntax.

A coroutine can suspend its execution without blocking the underlying thread, allowing other work to proceed.

For example:

```kotlin
suspend fun greet(name: String): String {
    delay(500)
    return "Hello, $name!"
}
```

The `suspend` modifier indicates that the function can suspend its execution.

The `delay` function suspends the coroutine for the specified duration without blocking the thread.

This differs from `Thread.sleep()`, which blocks the executing thread.

### `suspend` Functions

A suspending function can pause execution and resume later.

In this example, the service exposes a suspending greeting operation:

```kotlin
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    suspend fun greet(name: String): String {
        require(name.isNotBlank()) { "Name must not be blank." }

        delay(500)

        return greetingFormatter.format(name)
    }
}
```

The function performs three operations:

1. Validates the supplied name.
2. Suspends execution using `delay`.
3. Returns the formatted greeting.

The delay is included to demonstrate coroutine suspension. It does not represent an actual network or database operation.

### Why Use `suspend` in a WebFlux Controller?

Spring WebFlux supports suspending controller functions.

For example:

```kotlin
@GetMapping("/greeting")
suspend fun greeting(@RequestParam(required = false) name: String?): String {
    val resolvedName = name ?: "World"
    return greetingService.greet(resolvedName)
}
```

The controller can call the suspending service function directly.

Spring WebFlux integrates the suspending function with its reactive infrastructure, allowing the request to be processed asynchronously.

There is no need to manually create a `Mono` or call `runBlocking` inside the controller.

---

## `runBlocking` vs `suspend`

Kotlin provides different coroutine mechanisms for different situations.

### `suspend`

A suspending function can pause execution without blocking the executing thread.

```kotlin
suspend fun fetchGreeting(): String {
    delay(500)
    return "Hello!"
}
```

This is appropriate for coroutine-based application operations.

### `runBlocking`

`runBlocking` starts a coroutine and blocks the current thread until its execution completes.

```kotlin
fun main() = runBlocking {
    val greeting = fetchGreeting()
    println(greeting)
}
```

It is useful in command-line applications, examples, and certain testing scenarios where a synchronous entry point needs to execute suspending code.

It should generally not be used inside WebFlux controllers or services to bridge asynchronous application code.

Doing so would undermine the non-blocking execution model.

---

## Kotlin Flow

Kotlin Flow is an asynchronous stream abstraction used to represent a sequence of values that are produced over time.

Unlike a normal collection, a Flow does not immediately contain all its elements.

Instead, values are emitted when the Flow is collected.

For example:

```kotlin
fun getGreetings(): Flow<String> = flow {
    emit("Hello, Moses!")
    emit("Hello, John!")
    emit("Hello, Sarah!")
}
```

The `flow` builder creates a Flow, while `emit` produces individual values.

A Flow is cold by default, meaning its execution starts when a collector begins collecting it.

### Flow in the Service Layer

The example service exposes multiple greetings as a Flow:

```kotlin
fun getGreetings(): Flow<String> = flow {
    emit(greetingFormatter.format("Moses"))
    emit(greetingFormatter.format("John"))
    emit(greetingFormatter.format("Sarah"))
}
```

This demonstrates how a service can expose an asynchronous sequence of values using Kotlin Flow.

The values are produced when the Flow is collected.

### Flow and HTTP Responses

Spring WebFlux supports Kotlin Flow as a controller return type.

However, returning a Flow does not automatically mean that the HTTP response will be a JSON array.

The response representation depends on the selected HTTP message writer and media type.

In this example, returning `Flow<String>` directly produces a streamed text response rather than the JSON array expected by the test.

To expose the values as a conventional JSON array, the example collects the Flow into a list before returning it.

---

## Collecting a Flow into a List

The controller exposes the greetings endpoint as follows:

```kotlin
@GetMapping("/greetings")
suspend fun greetings(): List<String> =
    greetingService.getGreetings().toList()
```

The `toList()` terminal operation collects all values emitted by the Flow and stores them in a Kotlin list.

Spring WebFlux then serializes the list as a JSON array.

The resulting response looks like:

```json
[
    "Hello, Moses! Welcome to Kotlin WebFlux.",
    "Hello, John! Welcome to Kotlin WebFlux.",
    "Hello, Sarah! Welcome to Kotlin WebFlux."
]
```

This demonstrates an important distinction:

- Returning a `Flow` directly allows WebFlux to process the values as a stream.
- Collecting a `Flow` into a `List` produces a complete collection before the HTTP response is written.

The second approach is useful when the API contract expects a conventional JSON array.

However, collecting a Flow means all its elements must be available before the response can be returned. For large or continuously produced streams, collecting everything into memory may not be appropriate.

### Flow vs List

| Feature             | `Flow<T>`                                         | `List<T>`                           |
|---------------------|---------------------------------------------------|-------------------------------------|
| Nature              | Asynchronous stream                               | Collection                          |
| Evaluation          | When collected                                    | Values already available            |
| Production          | Can emit values over time                         | Contains existing elements          |
| Processing          | Supports asynchronous operations                  | Primarily synchronous               |
| HTTP representation | Depends on WebFlux message writers and media type | Commonly serialized as a JSON array |

The appropriate return type depends on the intended API behavior.

---

## Integrating Kotlin Coroutines with Project Reactor

Spring WebFlux is built on Project Reactor.

Project Reactor provides reactive types such as:

- `Mono<T>` for zero or one value.
- `Flux<T>` for zero or more values.

Kotlin Coroutines provide `suspend` functions and `Flow` for similar asynchronous programming scenarios.

Spring provides coroutine integration through the Kotlin and Reactor libraries.

The example includes:

- `kotlinx-coroutines-core`
- `kotlinx-coroutines-reactor`

These libraries provide the coroutine functionality and integration needed for Kotlin-based reactive applications.

Conceptually, the relationship looks like:

```text
Kotlin Application
       │
       ▼
Kotlin Coroutines
       │
       ├── suspend functions
       │
       └── Flow
       │
       ▼
Coroutine-Reactor Integration
       │
       ▼
Project Reactor
       │
       ├── Mono
       │
       └── Flux
       │
       ▼
Spring WebFlux
       │
       ▼
HTTP Response
```

The integration allows Kotlin coroutine-based code to participate in the reactive execution model without requiring developers to manually convert every operation into Reactor types.

---

## Application Structure

The example separates application startup, request handling, business logic, and formatting responsibilities.

### `KotlinWebFluxApplication`

The application entry point uses Spring Boot:

```kotlin
@SpringBootApplication(proxyBeanMethods = false)
class KotlinWebFluxApplication

fun main(args: Array<String>) {
    runApplication<KotlinWebFluxApplication>(*args)
}
```

`@SpringBootApplication` enables Spring Boot auto-configuration and component scanning.

`runApplication` is the Kotlin-friendly alternative to calling `SpringApplication.run()` directly.

Spring Boot detects the WebFlux dependency and configures the reactive web application infrastructure.

### `GreetingFormatter`

The formatter is responsible for creating greeting messages:

```kotlin
@Component
class GreetingFormatter {

    fun format(name: String): String =
        "Hello, $name! Welcome to Kotlin WebFlux."
}
```

It uses Kotlin string templates to insert the supplied name into the greeting.

Keeping formatting separate from the service makes the example easier to understand and test.

### `GreetingService`

The service contains the greeting operations:

```kotlin
@Service
class GreetingService(private val greetingFormatter: GreetingFormatter) {

    suspend fun greet(name: String): String {
        require(name.isNotBlank()) { "Name must not be blank." }

        delay(500)

        return greetingFormatter.format(name)
    }

    fun getGreetings(): Flow<String> = flow {
        emit(greetingFormatter.format("Moses"))
        emit(greetingFormatter.format("John"))
        emit(greetingFormatter.format("Sarah"))
    }
}
```

The service demonstrates two different coroutine programming approaches:

- A suspending function for a single asynchronous result.
- A Flow for a sequence of asynchronously produced values.

Constructor injection supplies the `GreetingFormatter` dependency.

### `GreetingController`

The controller exposes the service operations through HTTP endpoints:

```kotlin
@RestController
@RequestMapping("/api/kotlin/webflux")
class GreetingController(private val greetingService: GreetingService) {

    @GetMapping("/greeting")
    suspend fun greeting(@RequestParam(required = false) name: String?): String {
        val resolvedName = name ?: "World"
        return greetingService.greet(resolvedName)
    }

    @GetMapping("/greetings")
    suspend fun greetings(): List<String> = greetingService.getGreetings().toList()

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(exception: IllegalArgumentException): ResponseEntity<String> {
        return ResponseEntity.badRequest().body(exception.message ?: "Invalid request.")
    }
}
```

The controller exposes two endpoints.

#### Single Greeting

```http
GET /api/kotlin/webflux/greeting?name=Moses
```

The endpoint accepts an optional `name` parameter.

When the parameter is omitted, the controller uses `World` as the default name.

The controller calls the suspending service function and returns the resulting greeting.

#### Multiple Greetings

```http
GET /api/kotlin/webflux/greetings
```

The endpoint collects the Flow into a list and returns the greetings as a JSON array.

#### Exception Handling

The controller also defines an exception handler:

```kotlin
@ExceptionHandler(IllegalArgumentException::class)
fun handleIllegalArgumentException(exception: IllegalArgumentException): ResponseEntity<String> {
    return ResponseEntity.badRequest().body(exception.message ?: "Invalid request.")
}
```

The service uses Kotlin's `require()` function to validate the supplied name.

When the name is blank, `require()` throws an `IllegalArgumentException`.

An unhandled `IllegalArgumentException` is not automatically a `400 Bad Request` response in Spring WebFlux. Without explicit exception handling, it can result in `500 Internal Server Error`.

The controller's exception handler translates the exception into an HTTP `400 Bad Request` response.

This keeps input validation in the service while allowing the controller to define the corresponding HTTP response.

The handler is local to this controller. In a larger application, shared exception handling can be moved into a dedicated `@RestControllerAdvice`.

---

## Request Parameter Handling

The greeting endpoint uses:

```kotlin
@RequestParam(required = false) name: String?
```

This allows the request parameter to be absent.

The controller then resolves the default value:

```kotlin
val resolvedName = name ?: "World"
```

The Elvis operator (`?:`) returns `World` when `name` is `null`.

It does not replace an empty string.

This distinction is important because these requests have different meanings:

| Request                 | Parameter value | Result             |
|-------------------------|-----------------|--------------------|
| `/greeting?name=Moses`  | `Moses`         | Greeting for Moses |
| `/greeting`             | `null`          | Greeting for World |
| `/greeting?name=`       | Empty string    | `400 Bad Request`  |
| `/greeting?name=%20%20` | Whitespace      | `400 Bad Request`  |

The service validates the resolved value using:

```kotlin
require(name.isNotBlank()) { "Name must not be blank." }
```

Kotlin's `isNotBlank()` returns `false` for empty strings and strings containing only whitespace.

This ensures that invalid names are rejected.

---

## Why Not Use `defaultValue` in `@RequestParam`?

Spring supports specifying a default value directly:

```kotlin
@RequestParam(defaultValue = "World") name: String
```

However, a default value is applied when the request parameter is missing or empty.

That means:

```http
GET /api/kotlin/webflux/greeting?name=
```

would use `World` instead of allowing the service to reject the empty value.

This example intentionally distinguishes between a missing parameter and an explicitly supplied empty parameter.

Using:

```kotlin
@RequestParam(required = false) name: String?
```

allows the controller to apply a default only when the parameter is absent.

---

## HTTP Endpoints

The application exposes two GET endpoints.

| Method | Endpoint                        | Description                                                  | Response   |
|--------|---------------------------------|--------------------------------------------------------------|------------|
| GET    | `/api/kotlin/webflux/greeting`  | Returns a greeting for the supplied name or the default name | Plain text |
| GET    | `/api/kotlin/webflux/greetings` | Returns multiple greetings                                   | JSON array |

### Example: Greeting for a Supplied Name

Request:

```http
GET /api/kotlin/webflux/greeting?name=Moses
```

Response:

```text
Hello, Moses! Welcome to Kotlin WebFlux.
```

### Example: Greeting Without a Name

Request:

```http
GET /api/kotlin/webflux/greeting
```

Response:

```text
Hello, World! Welcome to Kotlin WebFlux.
```

### Example: Empty Name

Request:

```http
GET /api/kotlin/webflux/greeting?name=
```

Response:

```text
HTTP 400 Bad Request
```

Response body:

```text
Name must not be blank.
```

### Example: Multiple Greetings

Request:

```http
GET /api/kotlin/webflux/greetings
```

Response:

```json
[
    "Hello, Moses! Welcome to Kotlin WebFlux.",
    "Hello, John! Welcome to Kotlin WebFlux.",
    "Hello, Sarah! Welcome to Kotlin WebFlux."
]
```

---

## Testing with WebTestClient

The example uses `WebTestClient` to test the HTTP endpoints.

`WebTestClient` is designed for testing Spring WebFlux applications.

It supports sending HTTP requests and verifying:

- HTTP status codes.
- Response headers.
- Response content.
- JSON structures.
- Reactive application behavior.

The test class uses:

```kotlin
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GreetingControllerTest(@Autowired private val webTestClient: WebTestClient)
```

`@SpringBootTest` starts the application context with a random HTTP port.

`@AutoConfigureWebTestClient` configures a `WebTestClient` for testing the application.

### Testing the Application Context

The test verifies that the application context starts successfully.

This helps confirm that the Spring Boot application and its dependencies can be initialized.

### Testing a Supplied Name

```kotlin
@Test
fun shouldReturnGreetingForProvidedName() {
    webTestClient.get().uri("/api/kotlin/webflux/greeting?name=Moses").exchange().expectStatus().isOk
        .expectBody(String::class.java)
        .isEqualTo("Hello, Moses! Welcome to Kotlin WebFlux.")
}
```

This verifies that the endpoint accepts a supplied name and returns the expected greeting.

### Testing the Default Name

```kotlin
@Test
fun shouldReturnDefaultGreetingWhenNameIsNotProvided() {
    webTestClient.get().uri("/api/kotlin/webflux/greeting").exchange().expectStatus().isOk
        .expectBody(String::class.java)
        .isEqualTo("Hello, World! Welcome to Kotlin WebFlux.")
}
```

This verifies that the controller uses `World` when the request parameter is absent.

### Testing Empty Input

```kotlin
@Test
fun shouldReturnBadRequestWhenNameIsBlank() {
    webTestClient.get().uri("/api/kotlin/webflux/greeting?name=").exchange().expectStatus().isBadRequest
        .expectBody(String::class.java)
        .isEqualTo("Name must not be blank.")
}
```

This verifies that an explicitly empty name is rejected.

It also verifies that the controller's exception handler maps the validation exception to HTTP `400 Bad Request`.

### Testing Whitespace Input

```kotlin
@Test
fun shouldReturnBadRequestWhenNameContainsOnlyWhitespace() {
    webTestClient.get().uri { builder -> builder.path("/api/kotlin/webflux/greeting").queryParam("name", "  ").build() }
        .exchange().expectStatus().isBadRequest
        .expectBody(String::class.java)
        .isEqualTo("Name must not be blank.")
}
```

The URI builder is used to construct the query parameter correctly.

This is important because passing an already URL-encoded value through a URI template can result in double encoding.

For example:

```text
%20
```

represents a space, while:

```text
%2520
```

represents the literal text `%20` after decoding.

The test uses the actual whitespace value rather than a manually encoded string.

### Testing Multiple Greetings

```kotlin
@Test
fun shouldReturnMultipleGreetingsAsJsonArray() {
    webTestClient.get().uri("/api/kotlin/webflux/greetings").exchange().expectStatus().isOk
        .expectHeader().contentTypeCompatibleWith("application/json")
        .expectBody()
        .json(
            """
            [
                "Hello, Moses! Welcome to Kotlin WebFlux.",
                "Hello, John! Welcome to Kotlin WebFlux.",
                "Hello, Sarah! Welcome to Kotlin WebFlux."
            ]
            """.trimIndent()
        )
}
```

This verifies that the Flow is collected into a list and serialized as a JSON array.

It also verifies the response content type and the values returned by the endpoint.

---

## Why Use WebTestClient Instead of MockMvc?

`MockMvc` is commonly used to test Spring MVC applications.

`WebTestClient` is designed for reactive web applications and supports testing Spring WebFlux endpoints.

It can be used for both mock-based testing and end-to-end HTTP testing.

This example uses a random-port application environment, allowing `WebTestClient` to send requests to the running application.

This makes it appropriate for verifying the behavior of the WebFlux application as a whole.

---

## Request Processing Flow

A simplified view of the greeting endpoint is:

```text
HTTP GET Request
       │
       ▼
Spring WebFlux
       │
       ▼
GreetingController
       │
       ▼
GreetingService
       │
       ▼
Validate Name
       │
       ▼
Suspend with delay()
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

For the multiple-greetings endpoint:

```text
HTTP GET /greetings
       │
       ▼
GreetingController
       │
       ▼
GreetingService
       │
       ▼
Kotlin Flow
       │
       ▼
Collect Flow into List
       │
       ▼
Spring WebFlux
       │
       ▼
JSON Serialization
       │
       ▼
HTTP Response
```

---

## Running the Example

From the repository root:

```bash
mvn -pl 12-kotlin/kotlin-webflux spring-boot:run
```

The application starts on port `8080` by default.

### Test the Single Greeting Endpoint

```bash
curl "http://localhost:8080/api/kotlin/webflux/greeting?name=Moses"
```

Expected response:

```text
Hello, Moses! Welcome to Kotlin WebFlux.
```

### Test the Default Greeting

```bash
curl "http://localhost:8080/api/kotlin/webflux/greeting"
```

Expected response:

```text
Hello, World! Welcome to Kotlin WebFlux.
```

### Test an Empty Name

```bash
curl -i "http://localhost:8080/api/kotlin/webflux/greeting?name="
```

Expected status:

```text
HTTP/1.1 400 Bad Request
```

### Test Multiple Greetings

```bash
curl "http://localhost:8080/api/kotlin/webflux/greetings"
```

Expected response:

```json
[
    "Hello, Moses! Welcome to Kotlin WebFlux.",
    "Hello, John! Welcome to Kotlin WebFlux.",
    "Hello, Sarah! Welcome to Kotlin WebFlux."
]
```

---

## Running the Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-webflux test
```

To rebuild the module and its required dependencies before running the tests:

```bash
mvn -pl 12-kotlin/kotlin-webflux -am clean test
```

---

## Key Takeaways

- Spring WebFlux is Spring's reactive web framework for asynchronous and non-blocking applications.
- Kotlin integrates naturally with Spring WebFlux through coroutine support.
- `suspend` functions allow asynchronous operations to be written using sequential-looking syntax.
- Kotlin Coroutines can suspend execution without blocking the underlying thread.
- `runBlocking` blocks the current thread and should generally not be used in WebFlux controllers or services.
- Kotlin `Flow` represents an asynchronous stream of values.
- A Flow is cold by default and begins execution when collected.
- Spring WebFlux supports Kotlin Flow as a controller return type.
- Returning a Flow directly does not necessarily produce a JSON array.
- Collecting a Flow with `toList()` produces a collection that Spring WebFlux can serialize as a JSON array.
- `kotlinx-coroutines-reactor` provides integration between Kotlin Coroutines and Project Reactor.
- Missing and empty request parameters can have different meanings.
- Kotlin's `isNotBlank()` validates both empty strings and whitespace-only strings.
- Unhandled `IllegalArgumentException` exceptions can result in HTTP `500 Internal Server Error`.
- Exception handlers can translate application exceptions into appropriate HTTP responses.
- `WebTestClient` provides testing support for Spring WebFlux applications.

---

## Next Example

The Kotlin examples have now covered the fundamentals of the language, object-oriented features, null safety, extension functions, Spring configuration, dependency injection, Spring Boot, testing, coroutines, and WebFlux.

The next step is to update the main repository README to include the completed Kotlin module and its examples.
