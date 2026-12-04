# Kotlin Fundamentals

This example introduces **Kotlin fundamentals for Spring developers**.

It focuses on the core Kotlin language features that developers should understand before using Kotlin to build Spring applications.

The example uses a small, focused Kotlin application to demonstrate variables, type inference, functions, conditional expressions, loops, ranges, collections, and collection operations.

Although Kotlin is commonly used with Spring Boot, this example intentionally starts with the Kotlin language itself, without introducing Spring dependencies or framework configuration.

## What This Example Demonstrates

- What Kotlin is and why it is useful for Spring developers.
- Variable declarations using `val` and `var`.
- Type inference and Kotlin's basic types.
- Functions, parameters, and return types.
- String templates.
- Conditional expressions using `if`.
- Loops and ranges.
- Kotlin collections.
- Filtering and transforming collections.
- Sorting collections.
- Writing unit tests for Kotlin code using JUnit Jupiter and AssertJ.
- Compiling Kotlin source code with Maven.

---

## What Is Kotlin?

[Kotlin](https://kotlinlang.org/) is a statically typed programming language developed by JetBrains.

It runs on the Java Virtual Machine (JVM), interoperates with Java, and can be used to build applications across different platforms.

Kotlin is particularly relevant to Spring developers because it provides an alternative to Java while retaining access to the Java ecosystem.

Kotlin offers several language features that can make application code more concise and expressive:

- Type inference.
- Null safety.
- Data classes.
- Extension functions.
- Higher-order functions.
- Coroutines.
- Java interoperability.

Many of these features will be explored in subsequent examples in this module.

---

## Why Kotlin for Spring Developers?

Spring Framework and Spring Boot provide Kotlin support, allowing developers to build Spring applications using Kotlin instead of Java.

Kotlin works with existing Java libraries and frameworks, making it possible to use Spring's dependency injection, web development, data access, security, and testing capabilities.

For example, a Kotlin application can use Spring components and Java-based libraries without requiring an entirely separate ecosystem.

Understanding Kotlin fundamentals first makes it easier to understand how Kotlin integrates with Spring.

---

## Project Structure

### Main Classes

| File                        | Responsibility                                     |
|-----------------------------|----------------------------------------------------|
| `KotlinFundamentals.kt`     | Demonstrates fundamental Kotlin language features. |
| `Main.kt`                   | Provides an entry point for running the example.   |
| `KotlinFundamentalsTest.kt` | Tests the demonstrated Kotlin functionality.       |

---

## Variables and Type Inference

Kotlin provides two primary keywords for declaring variables: `val` and `var`.

### `val`

The `val` keyword declares a read-only variable.

Once initialized, the variable cannot be reassigned.

```kotlin
val language = "Kotlin"
```

This is similar to declaring a local variable with `final` in Java.

### `var`

The `var` keyword declares a mutable variable.

Its value can be changed after initialization.

```kotlin
var experience = 1

experience++
```

### Type Inference

Kotlin can infer a variable's type from its initial value.

For example:

```kotlin
val language = "Kotlin"
var experience = 1
```

The compiler infers `String` for `language` and `Int` for `experience`.

Explicit types can also be declared:

```kotlin
val language: String = "Kotlin"
var experience: Int = 1
```

This example demonstrates both variable declaration and mutation through:

```kotlin
fun demonstrateVariables(): String {
    val language = "Kotlin"
    var experience = 1

    experience++

    return "$language experience: $experience"
}
```

The method returns:

```text
Kotlin experience: 2
```

---

## Functions

Functions are declared using the `fun` keyword.

A function can accept parameters, define a return type, and contain executable statements.

For example:

```kotlin
fun calculateTotal(price: Double, quantity: Int): Double {
    return price * quantity
}
```

This function accepts:

- `price`: A `Double` representing the unit price.
- `quantity`: An `Int` representing the number of items.

It returns a `Double` representing the calculated total.

Calling the function:

```kotlin
calculateTotal(25.0, 3)
```

Produces:

```text
75.0
```

### Function Return Types

Kotlin supports explicit return types.

In the example:

```kotlin
fun calculateTotal(price: Double, quantity: Int): Double
```

The `Double` following the parentheses specifies the return type.

Functions that do not return a meaningful value can use `Unit`, although the return type can often be omitted.

---

## String Templates

Kotlin provides string templates for embedding variables and expressions directly inside strings.

For example:

```kotlin
val language = "Kotlin"
val experience = 2

println("$language experience: $experience")
```

Output:

```text
Kotlin experience: 2
```

Expressions can also be evaluated inside strings using `${...}`:

```kotlin
val price = 25.0
val quantity = 3

println("Total: ${price * quantity}")
```

Output:

```text
Total: 75.0
```

String templates reduce the need for explicit string concatenation.

---

## Conditional Expressions

Kotlin uses `if` and `else` for conditional execution.

Unlike Java, `if` can also be used as an expression that returns a value.

For example:

```kotlin
fun classifyNumber(number: Int): String {
    return if (number > 0) {
        "Positive"
    } else if (number < 0) {
        "Negative"
    } else {
        "Zero"
    }
}
```

The function classifies an integer as positive, negative, or zero.

Examples:

```kotlin
classifyNumber(10)  // Positive
classifyNumber(-5)  // Negative
classifyNumber(0)   // Zero
```

The value of the conditional expression is returned directly from the function.

This makes conditional logic concise without requiring a separate variable and assignment.

---

## Loops and Ranges

Kotlin provides ranges that make it convenient to work with sequences of values.

The range operator `..` creates a range that includes both its starting and ending values.

For example:

```kotlin
for (number in 1..5) {
    println(number)
}
```

Output:

```text
1
2
3
4
5
```

### Summing a Range

The example uses a `for` loop and a range to calculate the sum of integers:

```kotlin
fun sumRange(start: Int, endInclusive: Int): Int {
    var total = 0

    for (number in start..endInclusive) {
        total += number
    }

    return total
}
```

Calling:

```kotlin
sumRange(1, 5)
```

Produces:

```text
15
```

The range `1..5` includes the values `1`, `2`, `3`, `4`, and `5`.

Kotlin also provides other range operations, including:

```kotlin
1 until 5
```

This creates a range that excludes the upper boundary.

And:

```kotlin
5 downTo 1
```

This creates a descending range.

---

## Collections

Kotlin provides collection types for storing and manipulating groups of values.

Common collection types include:

- `List`
- `Set`
- `Map`

Kotlin distinguishes between read-only collection interfaces and mutable collection interfaces.

For example:

```kotlin
val names = listOf("Moses", "Sarah", "John")
```

`listOf()` creates a read-only list.

A mutable list can be created using:

```kotlin
val names = mutableListOf("Moses", "Sarah", "John")

names.add("Peter")
```

The example uses `List<String>` as a function parameter:

```kotlin
fun getActiveNames(names: List<String>): List<String>
```

This accepts a list of strings and returns another list of strings.

---

## Collection Operations

Kotlin provides collection operations that allow developers to filter, transform, and organize data.

These operations are particularly useful when working with application data.

### Filtering and Transforming

The example demonstrates filtering blank names and trimming whitespace:

```kotlin
fun getActiveNames(names: List<String>): List<String> {
    return names
        .filter { it.isNotBlank() }
        .map { it.trim() }
}
```

Consider the following input:

```kotlin
val names = listOf("Moses", "  Sarah  ", "", "John")
```

The `filter` operation removes blank entries:

```kotlin
.filter { it.isNotBlank() }
```

The `map` operation transforms each remaining entry by removing leading and trailing whitespace:

```kotlin
.map { it.trim() }
```

The resulting list is:

```text
[Moses, Sarah, John]
```

### Understanding Lambda Expressions

The expressions:

```kotlin
{ it.isNotBlank() }
```

and:

```kotlin
{ it.trim() }
```

are lambda expressions.

The implicit parameter `it` refers to the current element being processed.

This allows collection operations to express transformations without requiring separate loops.

### Sorting Collections

Kotlin also provides collection operations for sorting values.

The example uses:

```kotlin
fun getSortedNumbers(numbers: List<Int>): List<Int> {
    return numbers.sorted()
}
```

Calling:

```kotlin
getSortedNumbers(listOf(5, 2, 8, 1, 3))
```

Produces:

```text
[1, 2, 3, 5, 8]
```

The `sorted()` operation returns a new sorted list rather than modifying the original collection.

---

## Running the Example

The example includes a `main` function in `Main.kt`.

It creates an instance of `KotlinFundamentals` and invokes the demonstrated functions.

```kotlin
fun main() {
    val fundamentals = KotlinFundamentals()

    println(fundamentals.demonstrateVariables())
    println("Total: ${fundamentals.calculateTotal(25.0, 3)}")
    println("Number classification: ${fundamentals.classifyNumber(10)}")
    println("Range sum: ${fundamentals.sumRange(1, 5)}")

    val names = listOf("Moses", "  Sarah  ", "", "John")
    println("Active names: ${fundamentals.getActiveNames(names)}")

    val numbers = listOf(5, 2, 8, 1, 3)
    println("Sorted numbers: ${fundamentals.getSortedNumbers(numbers)}")
}
```

You can run the `main` function directly from IntelliJ IDEA by opening `Main.kt` and executing its `main` function.

---

## Expected Output

```text
Kotlin experience: 2
Total: 75.0
Number classification: Positive
Range sum: 15
Active names: [Moses, Sarah, John]
Sorted numbers: [1, 2, 3, 5, 8]
```

---

## Maven Configuration

This example uses Maven to manage dependencies and compile Kotlin source files.

The Kotlin Maven plugin is configured in the repository's root POM and activated in this module's POM.

### Kotlin Version

The example uses Kotlin `2.5.0`.

### JVM Target

Kotlin compilation targets Java 21, consistent with the repository's Java baseline.

### Source Directories

The Kotlin compiler is explicitly configured to use:

| Source directory  | Purpose                         |
|-------------------|---------------------------------|
| `src/main/kotlin` | Production Kotlin source files. |
| `src/test/kotlin` | Kotlin test source files.       |

The explicit source directory configuration ensures that Maven discovers the Kotlin source files during compilation.

---

## Testing Kotlin Code

The example uses JUnit Jupiter and AssertJ to test the Kotlin functionality.

The test class is:

```text
KotlinFundamentalsTest.kt
```

It verifies the behavior of the methods provided by `KotlinFundamentals`.

### Test Coverage

| Test                           | What It Verifies                                       |
|--------------------------------|--------------------------------------------------------|
| `shouldDemonstrateVariables`   | Variable declarations, mutation, and string templates. |
| `shouldCalculateTotal`         | Function parameters and arithmetic calculations.       |
| `shouldClassifyPositiveNumber` | Positive number classification.                        |
| `shouldClassifyNegativeNumber` | Negative number classification.                        |
| `shouldClassifyZero`           | Zero classification.                                   |
| `shouldCalculateRangeSum`      | Iteration over an inclusive range.                     |
| `shouldReturnActiveNames`      | Filtering blank entries and trimming whitespace.       |
| `shouldReturnSortedNumbers`    | Sorting a collection of integers.                      |

### Example Test

```kotlin
@Test
fun shouldReturnActiveNames() {
    val names = listOf("Moses", "  Sarah  ", "", "John")

    assertThat(fundamentals.getActiveNames(names))
        .containsExactly("Moses", "Sarah", "John")
}
```

The test verifies that blank entries are removed and that whitespace is trimmed from the remaining names.

### Running the Tests

From the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-fundamentals test
```

To perform a clean build and execute the tests, including the required parent project:

```bash
mvn -pl 12-kotlin/kotlin-fundamentals -am clean test
```

### Verified Test Results

The example was verified using Maven.

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

All eight tests passed.

---

## Kotlin and Java: A Brief Comparison

Kotlin and Java both run on the JVM, but Kotlin provides a more concise syntax for many common programming tasks.

| Concept                   | Java                               | Kotlin               |
|---------------------------|------------------------------------|----------------------|
| Variable declaration      | `String name = "Moses";`           | `val name = "Moses"` |
| Mutable variable          | `int count = 1;`                   | `var count = 1`      |
| Function declaration      | Method declaration                 | `fun`                |
| String interpolation      | String concatenation or formatting | String templates     |
| Conditional expressions   | `if` statement or ternary operator | `if` expression      |
| Collection filtering      | Streams API                        | `filter`             |
| Collection transformation | Streams API `map`                  | `map`                |
| Read-only list creation   | `List.of(...)`                     | `listOf(...)`        |

These differences illustrate some of the reasons developers choose Kotlin for JVM applications.

---

## Key Takeaways

- Kotlin is a statically typed programming language that runs on the JVM.
- Kotlin interoperates with Java and its ecosystem.
- `val` declares read-only variables, while `var` declares mutable variables.
- Type inference allows the compiler to determine types from initial values.
- Functions are declared using the `fun` keyword.
- Kotlin supports string templates for embedding variables and expressions.
- `if` can be used as an expression that returns a value.
- Ranges and loops provide convenient ways to iterate over values.
- Kotlin provides read-only and mutable collection interfaces.
- Collection operations such as `filter`, `map`, and `sorted` simplify data processing.
- JUnit Jupiter and AssertJ can be used to test Kotlin code.
- The Kotlin Maven plugin enables Maven to compile Kotlin production and test sources.
- Kotlin can be introduced into an existing Java-based Maven project without replacing its existing build structure.

---

## Next Example

The next example will explore **Kotlin Classes and Data Classes**, including class declarations, constructors, properties, object creation, and data classes.
