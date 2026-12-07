# Kotlin Null Safety

This example demonstrates **null safety in Kotlin**.

It focuses on how Kotlin's type system distinguishes between nullable and non-nullable values, how nullable values can be accessed safely, and how Kotlin provides operators and functions for handling values that may be absent.

The example uses a simple user-profile domain to demonstrate nullable properties, safe calls, the Elvis operator, safe casts, and other null-handling techniques.

## What This Example Demonstrates

- Nullable and non-nullable types.
- Declaring nullable variables using `?`.
- Assigning and checking `null`.
- Safe call operator (`?.`).
- Elvis operator (`?:`).
- Not-null assertion operator (`!!`).
- Safe casts (`as?`).
- Nullable function return types.
- Chaining safe calls.
- Using `let` with nullable values.
- Converting strings to integers safely.
- Filtering null values from collections.
- Explicitly handling missing required values.
- Testing nullable and non-nullable scenarios.

---

## What Is Null Safety?

Null safety is a language feature that helps prevent null-related runtime errors.

In Java, reference variables can generally hold `null`, even when the programmer does not expect them to. This can lead to `NullPointerException` when code attempts to access a property or invoke a method on a null reference.

Kotlin addresses this by distinguishing between nullable and non-nullable types.

For example:

```kotlin
val name: String = "Moses"
val email: String? = null
```

The first declaration represents a non-nullable string. It cannot be assigned `null`.

The second declaration represents a nullable string. It can contain either a string or `null`.

Kotlin enforces this distinction through its type system, helping developers handle potentially missing values explicitly.

---

## Nullable and Non-Nullable Types

By default, Kotlin types are non-nullable.

For example:

```kotlin
val name: String = "Moses"
```

The following assignment is not allowed:

```kotlin
val name: String = null
```

The compiler reports a type mismatch because `String` cannot hold `null`.

To declare a nullable type, append `?` to the type:

```kotlin
val email: String? = null
```

Now the variable can contain either a string or `null`.

The distinction can be summarized as:

| Type           | Can contain `null`? |
|----------------|---------------------|
| `String`       | No                  |
| `String?`      | Yes                 |
| `Int`          | No                  |
| `Int?`         | Yes                 |
| `UserProfile`  | No                  |
| `UserProfile?` | Yes                 |

This applies to user-defined types as well as Kotlin's built-in types.

### Nullable Properties in This Example

The `UserProfile` class contains both nullable and non-nullable properties:

```kotlin
class UserProfile(val name: String, val email: String?, val address: Address?)
```

The properties have different meanings:

- `name` is required and cannot be null.
- `email` is optional and can be null.
- `address` is optional and can be null.

The `Address` class also has a nullable property:

```kotlin
class Address(val city: String?)
```

This means an address can exist even when its city is unavailable.

These declarations allow the example to represent different situations without requiring placeholder values.

---

## Safe Call Operator (`?.`)

The safe call operator allows a property to be accessed or a function to be called only when the receiver is not null.

For example:

```kotlin
val email: String? = "moses@example.com"

val length = email?.length
```

If `email` is not null, Kotlin evaluates `email.length`.

If `email` is null, the expression evaluates to null instead of throwing a `NullPointerException`.

The example demonstrates this in `getEmailLength()`:

```kotlin
fun getEmailLength(email: String?): Int {
    return email?.length ?: 0
}
```

When an email address is available, the function returns its length.

When the email address is null, the safe call produces null and the Elvis operator supplies `0`.

For example:

```kotlin
println(getEmailLength("moses@example.com"))
println(getEmailLength(null))
```

Output:

```text
17
0
```

The safe call operator is useful whenever a value may be absent but accessing it should not cause an exception.

---

## Chained Safe Calls

Safe calls can be chained to navigate through multiple nullable properties.

Consider the following classes:

```kotlin
class UserProfile(val name: String, val email: String?, val address: Address?)

class Address(val city: String?)
```

A profile may not have an address, and an address may not have a city.

The example uses:

```kotlin
fun getCity(profile: UserProfile?): String? {
    return profile?.address?.city
}
```

Kotlin evaluates each property access only when the preceding value is not null.

The expression can be understood as:

```text
UserProfile?
     │
     ▼
   ?.address
     │
     ▼
   Address?
     │
     ▼
   ?.city
     │
     ▼
   String?
```

If the profile, address, or city is null, the result is null.

For example:

```kotlin
val profile = UserProfile(name = "Moses", email = "moses@example.com", address = Address("Kampala"))

println(getCity(profile))
println(getCity(null))
```

Output:

```text
Kampala
null
```

Chained safe calls avoid deeply nested null checks.

---

## Elvis Operator (`?:`)

The Elvis operator provides a fallback value when an expression evaluates to null.

Its syntax is:

```kotlin
value ?: fallback
```

If `value` is not null, it is returned.

Otherwise, the fallback expression is evaluated.

For example:

```kotlin
val email: String? = null

val displayEmail = email ?: "Email not provided"
```

The resulting value is:

```text
Email not provided
```

The example uses the Elvis operator in `getDisplayName()`:

```kotlin
fun getDisplayName(name: String?): String {
    return name ?: "Guest"
}
```

It also uses it when retrieving a profile name:

```kotlin
fun getNameOrDefault(profile: UserProfile?): String {
    return profile?.name ?: "Guest"
}
```

The operator is useful when a nullable value should be converted into a non-null value by providing a meaningful default.

### Elvis Operator with Exceptions

The Elvis operator can also be used to throw an exception when a required value is missing.

For example:

```kotlin
fun requireName(name: String?): String {
    return name ?: throw IllegalArgumentException("Name must not be null.")
}
```

This returns the name when it is available.

If the name is null, it throws an `IllegalArgumentException`.

This approach is useful when a value is required and continuing without it would be invalid.

---

## `let` with Nullable Values

Kotlin's `let` function executes a block of code with the receiver value as its argument.

It is commonly combined with a safe call to execute logic only when a nullable value is not null.

For example:

```kotlin
fun getUppercaseName(name: String?): String? {
    return name?.let {
        it.uppercase()
    }
}
```

The safe call ensures that the `let` block executes only when `name` is not null.

Inside the block, `it` represents the non-null string value.

For example:

```kotlin
println(getUppercaseName("Moses"))
println(getUppercaseName(null))
```

Output:

```text
MOSES
null
```

This pattern is useful when multiple operations should be performed only when a nullable value is available.

---

## Nullable Function Return Types

Kotlin allows functions to explicitly declare that they may return null.

For example:

```kotlin
fun parseInteger(value: String?): Int? {
    return value?.toIntOrNull()
}
```

The function accepts a nullable string and returns a nullable integer.

The `toIntOrNull()` function attempts to convert a string into an integer.

If conversion succeeds, it returns the integer.

If conversion fails, it returns null.

For example:

```kotlin
println(parseInteger("30"))
println(parseInteger("unknown"))
println(parseInteger(null))
```

Output:

```text
30
null
null
```

This is useful when failure to produce a value is an expected outcome rather than an exceptional condition.

Instead of throwing an exception for invalid numeric input, the function communicates the result through its nullable return type.

---

## Safe Cast Operator (`as?`)

Kotlin provides the safe cast operator `as?` to perform a type conversion without throwing an exception when the conversion is unsuccessful.

For example:

```kotlin
val value: Any? = "Kotlin"

val text = value as? String
```

If the value is a string, the cast succeeds.

If the value is not a string, the result is null.

The example demonstrates this using:

```kotlin
fun getStringValue(value: Any?): String? {
    return value as? String
}
```

Consider:

```kotlin
println(getStringValue("Kotlin"))
println(getStringValue(42))
println(getStringValue(null))
```

Output:

```text
Kotlin
null
null
```

### `as` vs `as?`

Kotlin provides two cast operators:

| Operator | Behavior                                                               |
|----------|------------------------------------------------------------------------|
| `as`     | Performs a cast and throws `ClassCastException` if the cast is invalid |
| `as?`    | Performs a safe cast and returns null if the cast is unsuccessful      |

Use `as?` when a failed cast is an expected possibility that should be handled safely.

---

## Not-Null Assertion Operator (`!!`)

Kotlin provides the not-null assertion operator `!!` to explicitly assert that a nullable value is not null.

For example:

```kotlin
val name: String? = "Moses"

val displayName: String = name!!
```

The assertion tells Kotlin to treat the value as non-null.

However, if the value is null, Kotlin throws a `NullPointerException`.

The example demonstrates this using:

```kotlin
fun forceUnwrap(value: String?): String {
    return value!!
}
```

When called with a non-null value:

```kotlin
println(forceUnwrap("Kotlin"))
```

The function returns:

```text
Kotlin
```

When called with null:

```kotlin
println(forceUnwrap(null))
```

It throws a `NullPointerException`.

### Why Avoid `!!`?

The not-null assertion operator bypasses Kotlin's normal null-safety protections.

It should be used only when the developer can guarantee that the value is not null.

Prefer safer alternatives when possible:

```kotlin
val displayName = name ?: "Guest"
```

or:

```kotlin
val length = name?.length
```

The example includes `!!` specifically to demonstrate its behavior and why it should be used cautiously.

---

## Filtering Null Values from Collections

Kotlin provides `filterNotNull()` to remove null elements from a collection.

Consider:

```kotlin
val names = listOf("Moses", null, "Sarah", null, "John")
```

The collection contains both strings and null values.

The example uses:

```kotlin
fun getNonNullNames(names: List<String?>): List<String> {
    return names.filterNotNull()
}
```

The function accepts a list of nullable strings and returns a list containing only non-null strings.

For example:

```kotlin
val names = listOf("Moses", null, "Sarah", null, "John")

println(getNonNullNames(names))
```

Output:

```text
[Moses, Sarah, John]
```

Notice the difference between the input and return types:

```kotlin
List<String?>
List<String>
```

The input allows null elements, while the returned collection contains only non-null strings.

This is useful when processing data that may contain missing values.

---

## Null Safety Flow

The example demonstrates several ways of handling nullable values.

A simplified view is:

```text
Nullable Value
      │
      ▼
 Is it null?
      │
      ├───────────────┐
      │               │
     No              Yes
      │               │
      ▼               ▼
 Use Value       Handle Absence
      │               │
      ▼               ▼
 Safe Call       Default Value
      │           Elvis Operator
      │               │
      └───────┬───────┘
              │
              ▼
       Continue Execution
```

Different operators provide different ways to handle missing values.

| Feature           | Purpose                                         |
|-------------------|-------------------------------------------------|
| `?`               | Declares a nullable type                        |
| `?.`              | Safely accesses a nullable receiver             |
| `?:`              | Provides a fallback value                       |
| `!!`              | Asserts that a value is not null                |
| `as?`             | Performs a safe type cast                       |
| `let`             | Executes a block with an available value        |
| `filterNotNull()` | Removes null elements from a collection         |
| `toIntOrNull()`   | Converts a string to an integer or returns null |

---

## Kotlin Null Safety vs Java Null Handling

Java allows reference variables to contain null without requiring nullable types to be declared explicitly.

For example:

```java
String name = null;

System.out.println(name.length());
```

This compiles but throws a `NullPointerException` at runtime.

Kotlin requires nullability to be expressed in the type:

```kotlin
val name: String? = null

println(name.length)
```

This does not compile because `name` is nullable.

The developer must handle the nullable value explicitly:

```kotlin
println(name?.length)
```

Or provide a fallback:

```kotlin
println(name?.length ?: 0)
```

The distinction allows Kotlin's compiler to identify many potentially unsafe null operations before the application runs.

However, Kotlin null safety does not eliminate every possible null-related runtime failure. Java interoperability, platform types, explicit assertions, and other JVM interactions can still introduce null-related problems.

---

## Testing Null Safety

The example uses JUnit 6 and AssertJ to verify the behavior of nullable and non-nullable values.

The tests are organized into two classes.

### `NullSafetyTest`

The tests cover:

- Returning a non-null display name.
- Returning a default display name when the input is null.
- Calculating email length.
- Handling a null email address.
- Retrieving a city through chained safe calls.
- Handling missing profiles and addresses.
- Returning a profile name or default value.
- Converting names to uppercase using `let`.
- Handling null values with `let`.
- Parsing valid integers.
- Handling invalid integer input.
- Handling null integer input.
- Successfully performing safe casts.
- Handling unsuccessful safe casts.
- Removing null elements from collections.
- Returning a required non-null name.
- Throwing an exception when a required name is missing.
- Successfully force-unwrapping a non-null value.
- Throwing an exception when force-unwrapping null.

### `UserProfileTest`

The tests cover:

- Creating a profile with all properties available.
- Creating a profile with nullable properties set to null.

### Test Coverage Summary

| Test Class        |  Tests | Main Focus                                                 |
|-------------------|-------:|------------------------------------------------------------|
| `NullSafetyTest`  |     20 | Nullable values, operators, conversions, and null handling |
| `UserProfileTest` |      2 | Nullable and non-nullable profile properties               |
| **Total**         | **22** |                                                            |

### Important Testing Detail

The example deliberately tests the not-null assertion operator with both non-null and null values.

For example:

```kotlin
assertThatNullPointerException().isThrownBy { nullSafety.forceUnwrap(null) }
```

This verifies that `!!` throws a `NullPointerException` when its value is null.

The test documents the behavior of the operator; it does not suggest using `!!` as the preferred approach to handling nullable values.

---

## Running the Example

The example is a standalone Kotlin application and does not require Spring Boot.

Run the `main()` function in `Main.kt` from IntelliJ IDEA.

Alternatively, compile and test the module from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-null-safety -am clean test
```

---

## Expected Output

Running `Main.kt` produces:

```text
Display name: Moses
Default display name: Guest
Email length: 17
Missing email length: 0
City: Kampala
Missing city: null
Profile name: Moses
Default profile name: Guest
Uppercase name: MOSES
Missing uppercase name: null
Parsed age: 30
Invalid age: null
String value: Kotlin
Non-string value: null
Non-null names: [Moses, Sarah, John]
```

---

## Running the Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-null-safety test
```

To clean and test the module together with its required upstream Maven projects:

```bash
mvn -pl 12-kotlin/kotlin-null-safety -am clean test
```

---

## Null Safety in Spring Applications

Null safety is particularly useful in Spring applications because application data often comes from external sources.

Examples include:

- HTTP request parameters.
- API request and response payloads.
- Database query results.
- Configuration properties.
- Optional relationships between domain objects.
- External service responses.

A Kotlin data class can represent an API response with optional information:

```kotlin
data class UserResponse(val name: String, val email: String?)
```

The `name` property is required, while `email` may be absent.

Spring applications can use Kotlin's nullability information when working with Kotlin classes and supported framework integrations.

However, nullability declarations should reflect the actual application contract. A property should not be declared nullable simply to avoid validation or initialization problems.

This example focuses on Kotlin language-level null safety. Spring-specific nullability and Java interoperability will be explored as part of the broader Kotlin and Spring integration topics.

---

## Important Considerations

- Kotlin types are non-nullable by default.
- Append `?` to a type to allow null values.
- Use `?.` to safely access nullable values.
- Use `?:` to provide meaningful fallback values.
- Use `as?` when a type cast may fail.
- Use `let` with safe calls to execute logic only when a value is available.
- Use nullable return types when an operation may legitimately produce no result.
- Use `filterNotNull()` to remove null elements from collections.
- Avoid `!!` unless the value is guaranteed to be non-null.
- Kotlin's null-safety protections do not eliminate every possible null-related runtime failure, particularly when interoperating with Java.

---

## Key Takeaways

- Kotlin distinguishes between nullable and non-nullable types at compile time.
- The `?` suffix declares a nullable type.
- Safe calls (`?.`) prevent unsafe access to nullable receivers.
- The Elvis operator (`?:`) provides fallback values.
- The not-null assertion (`!!`) can cause a `NullPointerException` and should be used cautiously.
- Safe casts (`as?`) return null when a cast fails.
- Nullable return types communicate that an operation may not produce a value.
- `let` provides a convenient way to operate on non-null values.
- `filterNotNull()` removes null elements from collections.
- Kotlin null safety helps prevent many common null-related programming errors.
- Java interoperability and platform types still require careful null handling.

---

## Next Example

The next example will explore **Kotlin Extension Functions**, including how to add functionality to existing classes without modifying their source code, defining extension properties, and using extensions to improve code readability.
