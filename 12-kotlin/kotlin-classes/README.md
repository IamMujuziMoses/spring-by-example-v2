# Kotlin Classes and Data Classes

This example demonstrates **classes and data classes in Kotlin**.

It focuses on how Kotlin defines classes, initializes objects, manages properties, and provides built-in functionality for representing and working with data.

The example uses a library domain to demonstrate an ordinary `LibraryMember` class and a `Book` data class.

## What This Example Demonstrates

- Declaring Kotlin classes.
- Primary constructors.
- Properties using `val` and `var`.
- Property visibility and custom setters.
- Initializer blocks (`init`).
- Member functions.
- Constructor argument validation with `require()`.
- Object state validation with `check()`.
- Kotlin data classes.
- Generated `equals()` and `hashCode()` methods.
- Generated `toString()` method.
- Copying objects with `copy()`.
- Destructuring declarations.
- Testing ordinary classes and data classes with JUnit 6 and AssertJ.

---

## What Are Classes in Kotlin?

A class is a blueprint for creating objects.

It defines the properties that describe an object and the functions that define its behavior.

Kotlin uses the `class` keyword to declare a class.

For example:

```kotlin
class LibraryMember(val name: String) {
    fun getSummary(): String {
        return "Library member: $name"
    }
}
```

An instance of this class can be created using:

```kotlin
val member = LibraryMember("Moses")
```

Unlike Java, Kotlin does not require the `new` keyword when creating objects.

---

## Primary Constructors

A primary constructor is declared directly in the class header.

It provides a concise way to define the parameters required when creating an object.

The `LibraryMember` class uses a primary constructor:

```kotlin
class LibraryMember(val name: String, initialBooksBorrowed: Int = 0)
```

The constructor accepts two parameters:

- `name`: The name of the library member.
- `initialBooksBorrowed`: The initial number of borrowed books, defaulting to `0`.

Kotlin allows constructor parameters to declare properties directly.

For example:

```kotlin
val name: String
```

This creates a read-only property initialized from the constructor argument.

A constructor parameter without `val` or `var` is not automatically a property.

In this example, `initialBooksBorrowed` is used to initialize another property inside the class.

---

## Properties: `val` and `var`

Kotlin uses `val` and `var` to declare properties.

### `val`

A `val` property is read-only after initialization.

```kotlin
val name: String = "Moses"
```

Once initialized, its reference cannot be reassigned.

### `var`

A `var` property is mutable and can be reassigned.

```kotlin
var booksBorrowed: Int = 0
```

The value can change during the object's lifetime.

### `private set`

Kotlin allows the setter of a mutable property to have restricted visibility.

The `LibraryMember` class uses:

```kotlin
var booksBorrowed: Int = initialBooksBorrowed
    private set
```

This means:

- The property can be read from outside the class.
- Only code inside the class can modify it.
- External callers cannot directly change the borrowed book count.

For example:

```kotlin
val member = LibraryMember("Moses")

println(member.booksBorrowed)

// Not allowed because the setter is private:
// member.booksBorrowed = 5
```

This helps the class maintain control over its internal state.

---

## Initializer Blocks (`init`)

Kotlin provides an `init` block for executing initialization logic when an object is created.

The `LibraryMember` class uses:

```kotlin
init {
    require(name.isNotBlank()) {
        "Member name must not be blank."
    }

    require(initialBooksBorrowed >= 0) {
        "Initial borrowed book count cannot be negative."
    }
}
```

The initializer block executes during object construction.

It validates the constructor arguments before the object is used.

For example:

```kotlin
val member = LibraryMember("Moses", 2)
```

This creates a valid member.

However:

```kotlin
val member = LibraryMember("", 2)
```

throws an `IllegalArgumentException` because the member name is blank.

Initializer blocks are useful when an object must satisfy certain conditions immediately after construction.

---

## Member Functions

Classes can contain functions that operate on their properties.

The `LibraryMember` class provides two member functions:

### Borrowing a Book

```kotlin
fun borrowBook() {
    booksBorrowed++
}
```

This increases the number of borrowed books.

### Returning a Book

```kotlin
fun returnBook() {
    check(booksBorrowed > 0) {
        "No borrowed books to return."
    }

    booksBorrowed--
}
```

This decreases the number of borrowed books.

The `check()` function verifies that the object is in a valid state before performing the operation.

If no books have been borrowed, it throws an `IllegalStateException`.

### Getting a Summary

```kotlin
fun getSummary(): String {
    return "$name has borrowed $booksBorrowed book(s)."
}
```

Kotlin string templates allow properties and expressions to be embedded directly in strings using `$` and `${}`.

For example:

```text
Moses has borrowed 2 book(s).
```

---

## `require()` vs `check()`

Kotlin provides `require()` and `check()` for validating conditions.

| Function    | Exception                  | Purpose                                               |
|-------------|----------------------------|-------------------------------------------------------|
| `require()` | `IllegalArgumentException` | Validates function or constructor arguments           |
| `check()`   | `IllegalStateException`    | Validates the current state of an object or operation |

In this example:

```kotlin
require(name.isNotBlank())
```

validates constructor input.

On the other hand:

```kotlin
check(booksBorrowed > 0)
```

validates whether returning a book is currently possible.

Both functions throw an exception when their conditions are false.

---

## What Are Data Classes?

A data class is a special type of Kotlin class designed primarily to hold data.

Kotlin generates several useful methods automatically based on the properties declared in its primary constructor.

A data class is declared using the `data` keyword:

```kotlin
data class Book(val title: String, val author: String, val pageCount: Int)
```

Kotlin automatically provides:

- `equals()`
- `hashCode()`
- `toString()`
- `componentN()`
- `copy()`

This reduces the amount of boilerplate code required when working with data objects.

---

## Data Class Properties

The `Book` data class defines three properties:

```kotlin
data class Book(val title: String, val author: String, val pageCount: Int)
```

These properties describe a book.

An instance can be created using named arguments:

```kotlin
val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)
```

Kotlin supports named arguments, making constructor calls easier to read.

Data classes can also contain initializer blocks and member functions.

For example, the `Book` class validates its constructor arguments:

```kotlin
init {
    require(title.isNotBlank()) {
        "Book title must not be blank."
    }

    require(author.isNotBlank()) {
        "Book author must not be blank."
    }

    require(pageCount > 0) {
        "Book page count must be greater than zero."
    }
}
```

It also provides a member function:

```kotlin
fun getSummary(): String {
    return "$title by $author ($pageCount pages)"
}
```

A data class is not restricted to storing properties. It can contain functions and initialization logic as well.

---

## Generated `toString()`

Kotlin automatically generates a readable `toString()` implementation for data classes.

For example:

```kotlin
val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

println(book)
```

Output:

```text
Book(title=Effective Kotlin, author=Marcin Moskala, pageCount=360)
```

This is useful for debugging and displaying object information.

An ordinary class does not automatically receive this property-based string representation.

---

## Generated `equals()` and `hashCode()`

One of the main differences between ordinary classes and data classes is how equality works by default.

### Ordinary Class Equality

An ordinary Kotlin class inherits the default equality behavior from `Any`.

Unless equality is explicitly overridden, two separate instances are not considered equal simply because their properties contain the same values.

For example:

```kotlin
class LibraryMember(val name: String)

val first = LibraryMember("Moses")
val second = LibraryMember("Moses")

println(first == second)
```

Output:

```text
false
```

### Data Class Equality

For data classes, Kotlin generates `equals()` and `hashCode()` based on the properties in the primary constructor.

For example:

```kotlin
val first = Book("Effective Kotlin", "Marcin Moskala", 360)
val second = Book("Effective Kotlin", "Marcin Moskala", 360)

println(first == second)
```

Output:

```text
true
```

The two objects are considered equal because their primary constructor properties contain equal values.

Their hash codes are also equal.

This is useful when comparing objects that represent the same data.

**Important:** Only properties declared in the primary constructor participate in the generated `equals()`, `hashCode()`, `toString()`, `copy()`, and destructuring components.

Properties declared separately inside the class body are not included automatically.

---

## Copying Data Class Objects

Kotlin data classes provide a generated `copy()` function.

It creates a new instance using the existing object's property values, with the option to override selected properties.

For example:

```kotlin
val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

val updatedBook = book.copy(pageCount = 400)
```

The resulting object has:

```text
Book(title=Effective Kotlin, author=Marcin Moskala, pageCount=400)
```

Properties that are not specified in the `copy()` call retain their original values.

The original object remains unchanged:

```kotlin
println(book.pageCount)
println(updatedBook.pageCount)
```

Output:

```text
360
400
```

This is particularly useful when working with immutable data.

The generated `copy()` function performs a shallow copy. If a data class contains mutable objects, those referenced objects are not automatically duplicated.

---

## Destructuring Declarations

Data classes support destructuring declarations through their generated `componentN()` functions.

Destructuring allows an object to be broken down into individual variables.

For example:

```kotlin
val book = Book(title = "Effective Kotlin", author = "Marcin Moskala", pageCount = 360)

val (title, author, pageCount) = book
```

The variables correspond to the order of the properties in the primary constructor.

Conceptually, Kotlin uses:

```kotlin
val title = book.component1()
val author = book.component2()
val pageCount = book.component3()
```

The generated component functions make it possible to extract individual property values without accessing each property explicitly.

---

## Ordinary Classes vs Data Classes

Both ordinary classes and data classes define objects, properties, constructors, and behavior.

However, they serve different purposes.

| Feature                 | Ordinary Class                   | Data Class   |
|-------------------------|----------------------------------|--------------|
| Declaration             | `class`                          | `data class` |
| Primary constructor     | Supported                        | Supported    |
| Properties              | Supported                        | Supported    |
| Member functions        | Supported                        | Supported    |
| Initializer blocks      | Supported                        | Supported    |
| Generated `equals()`    | No                               | Yes          |
| Generated `hashCode()`  | No                               | Yes          |
| Generated `toString()`  | No property-based implementation | Yes          |
| Generated `copy()`      | No                               | Yes          |
| Generated destructuring | No                               | Yes          |

### When to Use an Ordinary Class

Use an ordinary class when an object primarily represents behavior, manages state, or enforces business rules.

For example:

```kotlin
class LibraryMember(val name: String) {
    fun borrowBook() {
        // Update borrowing state
    }
}
```

### When to Use a Data Class

Use a data class when an object primarily represents a collection of data.

For example:

```kotlin
data class Book(val title: String, val author: String, val pageCount: Int)
```

Data classes are particularly useful for DTOs, request and response objects, and other data-carrying objects.

---

## Running the Example

The example is a standalone Kotlin application and does not require Spring Boot.

Run the `main()` function in `Main.kt` from IntelliJ IDEA.

Alternatively, compile and test the module from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-classes-and-data-classes -am clean test
```

---

## Expected Output

Running `Main.kt` produces:

```text
Moses has borrowed 2 book(s).
Moses has borrowed 1 book(s).
Effective Kotlin by Marcin Moskala (360 pages)
Book details: Book(title=Effective Kotlin, author=Marcin Moskala, pageCount=360)
Updated book: Book(title=Effective Kotlin, author=Marcin Moskala, pageCount=400)
Books are equal: true
Title: Effective Kotlin
Author: Marcin Moskala
Page count: 360
```

---

## Testing Classes and Data Classes

The example uses JUnit 6 and AssertJ for unit testing.

The tests are organized by the classes they verify.

### `LibraryMemberTest`

The tests cover:

- Creating a library member.
- Initializing the borrowed book count.
- Borrowing a book.
- Returning a book.
- Generating a member summary.
- Rejecting blank member names.
- Rejecting negative initial book counts.
- Preventing a book from being returned when none are borrowed.

### `BookTest`

The tests cover:

- Creating a book.
- Generating a book summary.
- Comparing books using generated equality methods.
- Verifying equal objects have equal hash codes.
- Copying a book with updated properties.
- Generating the expected string representation.
- Destructuring a book into individual properties.
- Rejecting blank book titles.
- Rejecting blank book authors.
- Rejecting non-positive page counts.

### Test Coverage Summary

| Test Class          |  Tests | Main Focus                                     |
|---------------------|-------:|------------------------------------------------|
| `LibraryMemberTest` |      8 | Constructors, properties, behavior, validation |
| `BookTest`          |      9 | Data class functionality and validation        |
| **Total**           | **17** |                                                |

### Running the Tests

Run all tests in the module:

```bash
mvn test
```

Or run the module and its required upstream Maven projects from the repository root:

```bash
mvn -pl 12-kotlin/kotlin-classes-and-data-classes -am clean test
```

The example was verified successfully with Maven:

```text
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

---

## Kotlin Classes in Spring Applications

Classes and data classes are important building blocks in Kotlin-based Spring applications.

Ordinary classes are commonly used for:

- Services.
- Components.
- Controllers.
- Configuration classes.
- Business logic.

Data classes are commonly used for:

- Data transfer objects (DTOs).
- Request and response models.
- API payloads.
- Data representations.
- Objects passed between application layers.

For example, a Kotlin data class can represent an API response:

```kotlin
data class BookResponse(
    val title: String,
    val author: String
)
```

A Spring controller can return this object, allowing Spring Boot's HTTP message conversion infrastructure to serialize it into JSON when configured appropriately.

This example focuses on Kotlin language features rather than Spring integration. Spring-specific class configuration and dependency injection will be covered in subsequent examples.

---

## Important Considerations

- Ordinary classes and data classes serve different purposes.
- Primary constructors provide a concise way to initialize objects.
- `val` creates read-only properties, while `var` creates mutable properties.
- A `private set` restricts external modification of a mutable property.
- Initializer blocks execute during object construction.
- `require()` validates arguments, while `check()` validates state.
- Data class equality is based on primary constructor properties.
- The generated `copy()` function creates a shallow copy.
- Destructuring follows the order of primary constructor properties.
- Data classes can contain member functions and initialization logic.

---

## Key Takeaways

- Kotlin classes define the properties and behavior of objects.
- Primary constructors provide a concise way to initialize objects.
- `val` and `var` control property mutability.
- `private set` allows controlled modification of properties.
- Initializer blocks enforce object initialization rules.
- Member functions define object behavior.
- `require()` and `check()` provide built-in validation mechanisms.
- Data classes reduce boilerplate when representing data.
- Kotlin generates `equals()`, `hashCode()`, `toString()`, `copy()`, and `componentN()` for data classes.
- Data classes are useful for DTOs and API models in Spring applications.
- Ordinary classes and data classes should be selected based on the responsibilities of the object.

---

## Next Example

The next example will explore **Kotlin Null Safety**, including nullable and non-nullable types, safe calls, the Elvis operator, safe casts, and handling nullable values in Kotlin applications.
