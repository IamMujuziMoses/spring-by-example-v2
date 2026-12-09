# Kotlin Coroutines

This example demonstrates **asynchronous programming using Kotlin Coroutines**.

It focuses on how Kotlin coroutines simplify asynchronous programming, how suspending functions work, how multiple coroutines can execute concurrently, and how coroutine-based code can be tested using virtual time.

## What This Example Demonstrates

- What Kotlin coroutines are and why they are useful.
- Suspending functions using `suspend`.
- Starting coroutines using `runBlocking`.
- Launching coroutines using `launch`.
- Executing concurrent operations using `async` and `await`.
- Coroutine scopes and structured concurrency.
- Suspending execution using `delay()`.
- The difference between `delay()` and `Thread.sleep()`.
- Exception handling in suspending functions.
- Testing suspending functions using `runTest`.
- Controlling coroutine execution using virtual time.
- Testing concurrent operations using `kotlinx-coroutines-test`.

---

## What Are Kotlin Coroutines?

Kotlin coroutines provide a way to write asynchronous and concurrent code using a sequential programming style.

They allow operations to suspend their execution without blocking the underlying thread.

This makes it easier to write code that performs operations such as:

- Fetching data from remote services.
- Reading and writing files.
- Performing database operations.
- Executing multiple independent operations concurrently.
- Handling long-running operations without unnecessarily blocking threads.

A simplified coroutine execution flow looks like:

```text
Coroutine Started
       |
       v
Execute Operation
       |
       v
Suspension Point
       |
       v
Other Work Can Execute
       |
       v
Coroutine Resumes
       |
       v
Operation Completes
```

Unlike ordinary blocking operations, a suspended coroutine does not need to occupy a thread while waiting.

Coroutines are lightweight compared to creating a separate thread for every asynchronous operation.

---

## Suspending Functions

A suspending function is a function that can suspend its execution without blocking the underlying thread.

In Kotlin, the `suspend` modifier identifies such functions.

For example:

```kotlin
suspend fun fetchGreeting(name: String): String {
    require(name.isNotBlank()) { "Name must not be blank." }

    delay(1_000)

    return "Hello, $name!"
}
```

The `fetchGreeting()` function:

1. Accepts a name.
2. Validates that the name is not blank.
3. Suspends execution for one second.
4. Returns a greeting.

The `delay()` function suspends the coroutine without blocking its thread.

### Important Characteristics

- A suspending function can suspend execution.
- It does not automatically execute on a background thread.
- It can call other suspending functions.
- It must be called from another suspending function or a coroutine.

A `suspend` function does not automatically make an operation asynchronous or non-blocking. The implementation of the operation matters.

---

## `runBlocking`

`runBlocking` creates a coroutine and blocks the current thread until that coroutine and its children complete.

It is commonly used to bridge ordinary blocking code with suspending functions.

Example:

```kotlin
fun main() = runBlocking {
    val greeting = coroutineService.fetchGreeting("Moses")

    println(greeting)
}
```

The execution flow is:

```text
Main Function
     |
     v
runBlocking
     |
     v
fetchGreeting()
     |
     v
delay()
     |
     v
Coroutine Suspends
     |
     v
Coroutine Resumes
     |
     v
Print Greeting
     |
     v
runBlocking Completes
```

### When to Use `runBlocking`

It is useful for:

- Simple command-line applications.
- Demonstrations and examples.
- Bridging blocking code with suspending APIs.
- Some testing scenarios.

It should not be used indiscriminately in application request-handling code because it blocks the calling thread.

---

## Launching Coroutines with `launch`

`launch` starts a new coroutine without directly returning a result.

It returns a `Job`, which can be used to manage the coroutine's lifecycle.

Example:

```kotlin
fun main() = runBlocking {
    launch {
        println("Executing a coroutine using launch.")
    }

    println("Main coroutine continues.")
}
```

The `launch` coroutine executes as a child of the `runBlocking` coroutine.

Conceptually:

```text
runBlocking
     |
     +----------------------+
     |                      |
     v                      v
 Main Coroutine       launch Coroutine
     |                      |
     v                      v
 Continue Work         Execute Task
     |                      |
     +----------+-----------+
                |
                v
        Both Complete
```

The parent coroutine waits for its child coroutines to complete before finishing.

### Important Characteristics

- `launch` is useful for starting work that does not need to return a value.
- It returns a `Job`.
- The coroutine executes within its coroutine scope.
- Child coroutines are managed by their parent.

---

## Executing Concurrent Operations with `async` and `await`

Sometimes an application needs to execute multiple independent operations and combine their results.

Kotlin provides `async` and `await` for this purpose.

### `async`

`async` starts a coroutine and returns a `Deferred` object.

The `Deferred` represents a result that will become available in the future.

### `await`

`await()` suspends the calling coroutine until the result is available.

Consider these two operations:

```kotlin
suspend fun fetchProfile(): String {
    delay(1_000)
    return "Profile loaded"
}

suspend fun fetchNotifications(): String {
    delay(1_000)
    return "Notifications loaded"
}
```

Each operation takes one second of virtual execution time in the example.

Running them sequentially would take approximately two seconds:

```kotlin
suspend fun fetchDashboard(): Dashboard {
    val profile = fetchProfile()
    val notifications = fetchNotifications()

    return Dashboard(profile = profile, notifications = notifications)
}
```

However, these operations are independent, so they can execute concurrently.

The example uses:

```kotlin
suspend fun fetchDashboard(): Dashboard = coroutineScope {
    val profile = async {
        fetchProfile()
    }

    val notifications = async {
        fetchNotifications()
    }

    Dashboard(profile = profile.await(), notifications = notifications.await())
}
```

Both operations start before the results are awaited.

Conceptually:

```text
             fetchDashboard()
                    |
          +---------+---------+
          |                   |
          v                   v
    async {                 async {
      fetchProfile()       fetchNotifications()
    }                        }
          |                   |
          v                   v
    Profile Loaded      Notifications Loaded
          |                   |
          +---------+---------+
                    |
                    v
                  await()
                    |
                    v
              Dashboard
```

Because both operations run concurrently, their combined duration is approximately one second rather than two seconds.

This assumes both operations have comparable durations and can actually make progress concurrently.

---

## Understanding `coroutineScope`

`coroutineScope` creates a new coroutine scope that is tied to the lifetime of its parent.

It is an important part of structured concurrency.

Structured concurrency ensures that child coroutines belong to a well-defined parent scope.

For example:

```kotlin
suspend fun fetchDashboard(): Dashboard = coroutineScope {
    val profile = async {
        fetchProfile()
    }

    val notifications = async {
        fetchNotifications()
    }

    Dashboard(profile = profile.await(), notifications = notifications.await())
}
```

The `coroutineScope` function ensures that:

- Both child coroutines belong to the same scope.
- The parent does not complete before its children.
- A failure in a child normally cancels the other children.
- The scope completes only after its child operations complete.

This makes concurrent operations easier to manage and reason about.

---

## `delay()` vs `Thread.sleep()`

Both functions introduce a waiting period, but they behave differently.

### `delay()`

```kotlin
suspend fun performOperation() {
    delay(1_000)
    println("Operation completed.")
}
```

`delay()` suspends the coroutine without blocking the underlying thread.

Other coroutines can use that thread while the suspended coroutine waits.

### `Thread.sleep()`

```kotlin
fun performOperation() {
    Thread.sleep(1_000)
    println("Operation completed.")
}
```

`Thread.sleep()` blocks the current thread.

The thread cannot execute other work during the waiting period.

### Comparison

| `delay()`                                             | `Thread.sleep()`                           |
|-------------------------------------------------------|--------------------------------------------|
| Suspends a coroutine.                                 | Blocks the current thread.                 |
| Does not block the underlying thread.                 | Prevents the thread from doing other work. |
| Designed for coroutine-based asynchronous operations. | A blocking JVM operation.                  |
| Can be controlled by coroutine test schedulers.       | Not controlled by virtual coroutine time.  |
| Requires a suspending context.                        | Can be called from ordinary functions.     |

For coroutine-based asynchronous operations, prefer suspending APIs rather than introducing blocking calls.

---

## Exception Handling in Coroutines

Suspending functions can throw exceptions just like ordinary Kotlin functions.

For example:

```kotlin
suspend fun fetchGreeting(name: String): String {
    require(name.isNotBlank()) {
        "Name must not be blank."
    }

    delay(1_000)

    return "Hello, $name!"
}
```

Calling the function with an empty or whitespace-only name throws an `IllegalArgumentException`.

The caller can handle the exception using ordinary Kotlin exception-handling mechanisms:

```kotlin
try {
    val greeting = coroutineService.fetchGreeting("")
    println(greeting)
} catch (exception: IllegalArgumentException) {
    println(exception.message)
}
```

Coroutines also have structured exception propagation.

When a child coroutine in a regular `coroutineScope` fails, its parent and sibling coroutines are normally cancelled.

This is important when multiple asynchronous operations depend on one another.

More advanced exception handling using `CoroutineExceptionHandler`, `supervisorScope`, and `SupervisorJob` is outside the scope of this example.

---

## Testing Kotlin Coroutines

The example uses:

- JUnit Jupiter for test execution.
- AssertJ for assertions.
- `kotlinx-coroutines-test` for coroutine testing.

Coroutine-based code needs a testing approach that understands suspending functions and coroutine scheduling.

The `kotlinx-coroutines-test` library provides utilities for this purpose.

### `runTest`

`runTest` creates a coroutine test scope and executes suspending test code.

Example:

```kotlin
@Test
fun shouldReturnGreetingAfterDelay() = runTest {
    val greeting = coroutineService.fetchGreeting("Moses")

    assertThat(greeting).isEqualTo("Hello, Moses!")
}
```

Unlike `runBlocking`, `runTest` uses a test scheduler that can control supported coroutine delays.

This allows tests to execute without waiting for the actual delay duration.

### Testing Exceptions

The example verifies that invalid names cause an exception.

```kotlin
@Test
fun shouldThrowIllegalArgumentExceptionWhenNameIsBlank() = runTest {
    try {
        coroutineService.fetchGreeting("")
        throw AssertionError("Expected IllegalArgumentException")
    } catch (exception: IllegalArgumentException) {
        assertThat(exception.message)
            .isEqualTo("Name must not be blank.")
    }
}
```

The same approach is used to test whitespace-only names.

### Testing Concurrent Operations

The example verifies that both dashboard operations return the expected results:

```kotlin
@Test
fun shouldFetchDashboardUsingConcurrentCoroutines() = runTest {
    val dashboard = coroutineService.fetchDashboard()

    assertThat(dashboard.profile).isEqualTo("Profile loaded")
    assertThat(dashboard.notifications).isEqualTo("Notifications loaded")
}
```

---

## Testing with Virtual Time

One of the useful features of `kotlinx-coroutines-test` is virtual time.

Instead of waiting for real time to pass, the test scheduler can advance the coroutine's virtual clock.

For example:

```kotlin
@Test
fun shouldSuspendBeforeReturningGreeting() = runTest {
    val greeting = async {
        coroutineService.fetchGreeting("Moses")
    }

    advanceTimeBy(999.milliseconds)

    assertThat(greeting.isCompleted).isFalse()

    advanceUntilIdle()

    assertThat(greeting.await()).isEqualTo("Hello, Moses!")
}
```

The test performs the following steps:

1. Starts the greeting operation asynchronously.
2. Advances virtual time by 999 milliseconds.
3. Verifies that the operation has not completed.
4. Advances the scheduler until there is no remaining scheduled work.
5. Retrieves and verifies the greeting.

The greeting operation has a delay of one second, so it should not complete after only 999 milliseconds.

### `advanceTimeBy()`

Advances the test scheduler's virtual clock by the specified duration.

```kotlin
advanceTimeBy(999.milliseconds)
```

### `advanceUntilIdle()`

Advances virtual time until no more scheduled tasks remain.

```kotlin
advanceUntilIdle()
```

### `currentTime`

Returns the current virtual time of the test scheduler.

```kotlin
assertThat(currentTime).isEqualTo(1_000)
```

This allows the test to verify that concurrent operations complete within the expected virtual duration.

The example uses `@OptIn(ExperimentalCoroutinesApi::class)` at the test class level where required by the coroutine-test API.

---

## Understanding the Concurrency Test

The example includes:

```kotlin
@Test
fun shouldCompleteConcurrentDashboardOperationsWithinOneSecond() = runTest {
    val dashboard = coroutineService.fetchDashboard()

    assertThat(dashboard.profile).isEqualTo("Profile loaded")
    assertThat(dashboard.notifications).isEqualTo("Notifications loaded")
    assertThat(currentTime).isEqualTo(1_000)
}
```

Both `fetchProfile()` and `fetchNotifications()` suspend for one second.

Because they are launched using `async` within the same `coroutineScope`, their delays overlap.

The expected virtual execution time is therefore 1,000 milliseconds.

### Sequential Execution

```text
fetchProfile()
      |
      v
  1 second
      |
      v
fetchNotifications()
      |
      v
  1 second
      |
      v
   Complete

Total: 2 seconds
```

### Concurrent Execution

```text
fetchProfile()       fetchNotifications()
      |                      |
      v                      v
  1 second                1 second
      |                      |
      +----------+-----------+
                 |
                 v
              Complete

Total: 1 second
```

This demonstrates how independent operations can be executed concurrently.

The virtual-time assertion is useful for testing the scheduling behavior without relying on real elapsed time.

---

## Coroutine Testing Best Practices

When testing coroutine-based code:

- Use `runTest` for suspending test functions.
- Prefer virtual time over real delays.
- Use `advanceTimeBy()` to advance time deliberately.
- Use `advanceUntilIdle()` to complete scheduled work.
- Use `currentTime` when verifying virtual execution duration.
- Avoid `Thread.sleep()` in coroutine tests.
- Avoid introducing nested `runTest` scopes.
- Keep coroutine operations structured within their parent scopes.

---

## Running the Example

From the repository root, compile the module:

```bash
mvn -pl 12-kotlin/kotlin-coroutines -am compile
```

The example can then be executed by running the `main` function in `Main.kt` from your IDE.

The application demonstrates coroutine execution and prints the greeting and dashboard results.

---

## Running the Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-coroutines -am clean test
```

The test suite covers suspending functions, validation exceptions, concurrent operations, and virtual-time behavior.

---

## Test Coverage

The example contains eight tests.

| Test Class             | Tests | Coverage                                                                 |
|------------------------|------:|--------------------------------------------------------------------------|
| `CoroutineServiceTest` |     8 | Suspending functions, validation, concurrent execution, and virtual time |
| **Total**              | **8** |                                                                          |

---

## Key Takeaways

- Kotlin coroutines simplify asynchronous and concurrent programming.
- The `suspend` modifier identifies functions that can suspend execution.
- Suspending a coroutine does not necessarily block its underlying thread.
- `runBlocking` bridges blocking code with suspending functions.
- `launch` starts a coroutine that does not directly return a result.
- `async` starts a coroutine that produces a result.
- `await()` retrieves the result of an asynchronous operation.
- `coroutineScope` provides structured concurrency.
- `delay()` suspends a coroutine, whereas `Thread.sleep()` blocks a thread.
- Coroutines support ordinary Kotlin exception handling and structured cancellation.
- `runTest` makes coroutine-based tests easier to execute.
- Virtual time allows tests to verify delays and concurrency without waiting for real time.

---

## Next Example

The next example will explore **Kotlin with WebFlux**, demonstrating how Kotlin coroutines integrate with Spring WebFlux to build asynchronous, non-blocking web applications using suspending controller functions.
