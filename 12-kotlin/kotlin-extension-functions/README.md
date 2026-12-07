# Kotlin Extension Functions

This example demonstrates **extension functions** in Kotlin.

It focuses on how Kotlin allows developers to add functionality to existing classes without modifying their source code, creating subclasses, or introducing additional wrapper classes.

The example uses extension functions with common Kotlin types, including `String`, `List`, `Iterable`, and `Int`.

## What This Example Demonstrates

- What Kotlin extension functions are.
- Declaring extension functions using receiver types.
- Calling extension functions as if they were members of an existing class.
- Creating extension functions for standard library types.
- Working with generic extension functions.
- Defining extension functions for nullable receivers.
- Returning nullable values from extension functions.
- Understanding static resolution of extension functions.
- Organizing extension functions into separate Kotlin files.
- Testing extension functions with JUnit and AssertJ.

---

## What Are Extension Functions?

Extension functions allow you to add new functions to an existing type without modifying the original class.

For example, Kotlin's `String` class provides several built-in operations, but an application may need additional functionality such as counting words.

Instead of creating a utility class:

```kotlin
StringUtils.wordCount("Kotlin extension functions")
```

Kotlin allows you to define an extension function:

```kotlin
fun String.wordCount(): Int {
    return trim().takeIf { it.isNotEmpty() } ?.split(Regex("\\s+")) ?.size ?: 0
}
```

It can then be called directly on a string:

```kotlin
val count = "Kotlin extension functions".wordCount()
```

The function behaves syntactically like a member function, making the calling code more readable.

However, extension functions do not actually modify the original class.

---

## Extension Function Syntax

An extension function is declared by specifying the receiver type before the function name.

The general syntax is:

```kotlin
fun ReceiverType.functionName(parameters): ReturnType {
    // Function implementation
}
```

For example:

```kotlin
fun String.wordCount(): Int {
    return trim().takeIf { it.isNotEmpty() } ?.split(Regex("\\s+")) ?.size ?: 0
}
```

The important parts are:

| Component   | Description                                           |
|-------------|-------------------------------------------------------|
| `fun`       | Declares a function.                                  |
| `String`    | The receiver type being extended.                     |
| `wordCount` | The extension function name.                          |
| `()`        | The function parameter list.                          |
| `Int`       | The return type.                                      |
| `this`      | Refers to the receiver inside the extension function. |

The receiver is the object on which the extension function is called.

For example:

```kotlin
val message = "Hello Kotlin"

println(message.wordCount())
```

Inside the extension function, `this` refers to `message`.

---

## String Extension Functions

The example defines three extension functions for Kotlin's `String` type.

### Word Count

The `wordCount()` extension counts the words in a string.

```kotlin
fun String.wordCount(): Int {
    return trim().takeIf { it.isNotEmpty() } ?.split(Regex("\\s+")) ?.size ?: 0
}
```

Usage:

```kotlin
val message = "Kotlin extension functions are useful"

println(message.wordCount())
```

Output:

```text
5
```

The implementation uses several Kotlin standard library features:

- `trim()` removes leading and trailing whitespace.
- `takeIf()` returns the string when it satisfies the supplied condition.
- `isNotEmpty()` checks whether the trimmed string contains characters.
- `split(Regex("\\s+"))` separates words using one or more whitespace characters.
- The safe-call operator `?.` avoids invoking `split()` when the string is empty.
- The Elvis operator `?:` provides `0` when there are no words.

This implementation also handles empty and whitespace-only strings.

```kotlin
println("".wordCount())
println("   ".wordCount())
```

Output:

```text
0
0
```

### Palindrome Check

The `isPalindrome()` extension checks whether a string reads the same forward and backward.

```kotlin
fun String.isPalindrome(): Boolean {
    val normalized = filter { it.isLetterOrDigit() }.lowercase()
    return normalized == normalized.reversed()
}
```

Usage:

```kotlin
println("Never odd or even".isPalindrome())
println("Kotlin".isPalindrome())
```

Output:

```text
true
false
```

The implementation:

1. Uses `filter()` to retain only letters and digits.
2. Uses `lowercase()` to make the comparison case-insensitive.
3. Uses `reversed()` to reverse the normalized string.
4. Compares the original normalized value with its reversed value.

Punctuation, spaces, and letter casing do not affect the comparison.

For example:

```kotlin
println("A man, a plan, a canal: Panama!".isPalindrome())
```

Output:

```text
true
```

### Extension Functions on Nullable Receivers

Extension functions can also be defined for nullable receiver types.

The `orDefault()` extension demonstrates this:

```kotlin
fun String?.orDefault(default: String = "N/A"): String {
    return this ?: default
}
```

Notice the nullable receiver:

```kotlin
String?
```

Unlike `String`, `String?` allows the receiver to be `null`.

Usage:

```kotlin
val name: String? = null

println(name.orDefault())
println(name.orDefault("Guest"))
```

Output:

```text
N/A
Guest
```

When the receiver is not null, the original value is returned.

When it is null, the supplied default value is returned.

This demonstrates how extension functions can provide convenient operations for nullable values without requiring the caller to perform a null check every time.

---

## Collection Extension Functions

Kotlin supports extension functions for collection types.

The example defines two collection extensions.

### Generic Extension Functions

An extension function can use a generic type parameter.

For example:

```kotlin
fun <T> List<T>.secondOrNull(): T? {
    return getOrNull(1)
}
```

The `<T>` declaration allows the extension to work with lists containing different types of elements.

The receiver type is:

```kotlin
List<T>
```

The return type is:

```kotlin
T?
```

The function returns the second element when it exists, or `null` otherwise.

Usage:

```kotlin
val names = listOf("Moses", "Sarah", "John")

println(names.secondOrNull())
```

Output:

```text
Sarah
```

It also works with an empty list or a list containing only one element:

```kotlin
println(emptyList<String>().secondOrNull())
println(listOf("Moses").secondOrNull())
```

Output:

```text
null
null
```

The implementation uses `getOrNull(1)`, which safely retrieves an element at the specified index without throwing an exception when the index is unavailable.

Because the extension is generic, it can also be used with other types:

```kotlin
val numbers = listOf(10, 20, 30)

println(numbers.secondOrNull())
```

Output:

```text
20
```

### Counting Element Frequencies

The `frequencies()` extension counts how many times each element occurs in a collection.

```kotlin
fun <T> Iterable<T>.frequencies(): Map<T, Int> {
    return groupingBy { it }.eachCount()
}
```

This extension uses `Iterable<T>` rather than `List<T>`.

That means it can be used with any collection that implements `Iterable`, not just lists.

Usage:

```kotlin
val fruits = listOf("Apple", "Banana", "Apple", "Orange", "Banana", "Apple")

println(fruits.frequencies())
```

Output:

```text
{Apple=3, Banana=2, Orange=1}
```

The implementation uses:

- `groupingBy { it }` to group elements by their values.
- `eachCount()` to count the occurrences of each element.

The result is a map where each key represents an element and its value represents the number of occurrences.

An empty collection produces an empty map.

---

## Number Extension Functions

The example also defines extension functions for Kotlin's `Int` type.

### Checking Even Numbers

The `isEven()` extension determines whether an integer is even.

```kotlin
fun Int.isEven(): Boolean {
    return this % 2 == 0
}
```

Usage:

```kotlin
println(6.isEven())
println(7.isEven())
```

Output:

```text
true
false
```

The `this` keyword refers to the integer on which the extension function is called.

The modulo operator `%` returns the remainder after division.

An integer is even when dividing it by two produces a remainder of zero.

### Checking Odd Numbers

The `isOdd()` extension determines whether an integer is odd.

```kotlin
fun Int.isOdd(): Boolean {
    return this % 2 != 0
}
```

Usage:

```kotlin
println(7.isOdd())
println(6.isOdd())
```

Output:

```text
true
false
```

Negative integers are also handled correctly.

### Calculating a Square

The `square()` extension returns the square of an integer.

```kotlin
fun Int.square(): Long {
    return toLong() * toLong()
}
```

Usage:

```kotlin
println(6.square())
println((-5).square())
```

Output:

```text
36
25
```

The implementation converts the receiver to `Long` before multiplication.

This reduces the risk of integer overflow compared with performing the multiplication directly as an `Int`.

It does not eliminate the possibility of `Long` overflow for sufficiently large values.

---

## Extension Functions and Static Resolution

An important characteristic of Kotlin extension functions is that they are resolved statically.

This means the extension function that gets called is determined by the declared type of the receiver at compile time, rather than the runtime type of the object.

Consider:

```kotlin
open class Animal

class Dog : Animal()

fun Animal.description(): String {
    return "An animal"
}

fun Dog.description(): String {
    return "A dog"
}
```

Now consider:

```kotlin
val dog = Dog()

println(dog.description())

val animal: Animal = dog

println(animal.description())
```

Output:

```text
A dog
An animal
```

Although both variables refer to the same `Dog` object, the selected extension function depends on the declared receiver type.

This is different from ordinary member-function overriding, where runtime dispatch determines which implementation is executed.

Extension functions do not provide polymorphic dispatch.

---

## Extension Functions Do Not Modify Existing Classes

Extension functions provide additional syntax and functionality without changing the original class.

For example:

```kotlin
fun String.wordCount(): Int {
    // Implementation
}
```

This does not add a real `wordCount()` member to Kotlin's `String` class.

Instead, the Kotlin compiler resolves the extension function and generates the necessary static method invocation.

Conceptually:

```text
Extension Function Declaration
          │
          ▼
Receiver Type: String
          │
          ▼
Extension Function
          │
          ▼
Compiler Resolves Function Call
          │
          ▼
Static Method Invocation
```

This distinction is important when working with existing libraries and frameworks.

Extension functions improve readability, but they do not change the underlying API or behavior of the original class.

---

## Organizing Extension Functions

The example separates extension functions into files according to the receiver types they extend. 

This organization keeps related extension functions together.

For example:

- `StringExtensions.kt` contains extensions for `String`.
- `CollectionExtensions.kt` contains extensions for collection types.
- `NumberExtensions.kt` contains extensions for `Int`.
- `Main.kt` demonstrates how to use the extensions.

Extension functions can be declared at the top level of a Kotlin file. They do not need to be placed inside a class.

This makes them easy to organize into reusable groups.

---

## Testing Extension Functions

The example uses JUnit Jupiter and AssertJ to test the extension functions.

Each group of extensions has its own test class.

| Test class                 | Responsibility                                  |
|----------------------------|-------------------------------------------------|
| `StringExtensionsTest`     | Tests string extensions and nullable receivers. |
| `CollectionExtensionsTest` | Tests generic collection extensions.            |
| `NumberExtensionsTest`     | Tests integer extensions.                       |

### Testing String Extensions

The tests verify:

- Word counting with ordinary whitespace.
- Word counting with consecutive whitespace.
- Empty and whitespace-only strings.
- Palindrome detection.
- Case-insensitive palindrome detection.
- Palindrome detection with punctuation.
- Nullable receiver behavior.
- Default values.
- Custom default values.

Example:

```kotlin
@Test
fun `should return the default value when nullable receiver is null`() {
    val name: String? = null

    assertThat(name.orDefault()).isEqualTo("N/A")
}
```

### Testing Collection Extensions

The tests verify:

- Retrieving the second element.
- Handling empty lists.
- Handling lists with only one element.
- Counting element frequencies.
- Handling empty collections.

Example:

```kotlin
@Test
fun `should return null when list is empty`() {
    assertThat(emptyList<String>().secondOrNull()).isNull()
}
```

### Testing Number Extensions

The tests verify:

- Positive even numbers.
- Negative even numbers.
- Positive odd numbers.
- Negative odd numbers.
- Squaring positive numbers.
- Squaring negative numbers.
- Squaring zero.

Example:

```kotlin
@Test
fun `should calculate the square of a negative number`() {
    assertThat((-5).square()).isEqualTo(25L)
}
```

### Test Coverage

The example contains 21 unit tests.

| Test class                 |  Tests |
|----------------------------|-------:|
| `StringExtensionsTest`     |      9 |
| `CollectionExtensionsTest` |      5 |
| `NumberExtensionsTest`     |      7 |
| **Total**                  | **21** |

These tests cover normal behavior, empty collections, nullable values, and boundary cases relevant to the implemented extensions.

---

## Extension Functions in Spring Applications

Extension functions are particularly useful when developing Kotlin applications with Spring.

They can improve readability and reduce repetitive utility code.

For example, an application might define extensions for:

- Converting domain objects into response objects.
- Formatting values.
- Extracting information from request objects.
- Providing convenient operations for collections.
- Simplifying validation or transformation logic.

A simple example might look like:

```kotlin
fun User.toResponse(): UserResponse {
    return UserResponse(id = id, name = name)
}
```

This allows conversion to be expressed naturally:

```kotlin
val response = user.toResponse()
```

The extension function does not modify the `User` class.

It simply provides a convenient operation that can be used wherever the extension is in scope.

This example intentionally uses pure Kotlin and does not introduce Spring dependencies. Spring-specific Kotlin integration will be explored in subsequent examples.

---

## Important Considerations

Extension functions are useful, but they should be applied thoughtfully.

### They Do Not Override Member Functions

If a class already defines a member function with the same signature as an extension function, the member function takes precedence.

### They Are Statically Resolved

Extension functions are resolved using the declared receiver type, not the runtime type.

### They Do Not Add Actual Members

Extension functions do not modify the original class or its compiled API.

### They Must Be in Scope

An extension function must be accessible in the current scope. Extensions declared in another package may need to be imported explicitly.

### Avoid Excessive Extensions

Extension functions should represent meaningful operations related to the receiver type.

Creating too many unrelated extensions can make a codebase harder to navigate and understand.

---

## Running the Example

From the repository root:

```bash
mvn -pl 12-kotlin/kotlin-extension-functions compile
```

To run the example, execute the `main()` function in `Main.kt` from your IDE.

---

## Running the Tests

Run the tests from the module:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-extension-functions test
```

To run the module and its required Maven projects from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-extension-functions -am clean test
```

---

## Key Takeaways

- Extension functions allow new functionality to be added to existing types without modifying their source code.
- The receiver type determines which type is being extended.
- Extension functions can be declared at the top level of Kotlin files.
- They can be used with standard library types such as `String`, `List`, `Iterable`, and `Int`.
- Generic extension functions can work with multiple element types.
- Nullable receiver types allow extension functions to operate on nullable values.
- The `this` keyword refers to the receiver inside an extension function.
- Extension functions are resolved statically.
- Extension functions do not modify the original class or provide polymorphic dispatch.
- Organizing extensions by responsibility makes them easier to maintain and reuse.
- Extension functions can improve readability in Kotlin and Spring applications.

---

## Next Example

The next example will explore **Kotlin Configuration**, including how Kotlin classes and functions can be used to define application configuration.
