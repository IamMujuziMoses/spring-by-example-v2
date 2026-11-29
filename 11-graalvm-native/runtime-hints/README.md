# Runtime Hints

This example demonstrates **Spring Runtime Hints** and how they help prepare applications for GraalVM Native Image compilation.

It focuses on registering metadata for application features that rely on dynamic behavior, such as Java reflection, classpath resource access, and JDK dynamic proxies.

The example uses Spring's `RuntimeHintsRegistrar` API to register the required metadata and `@ImportRuntimeHints` to integrate those registrations into the application.

## What This Example Demonstrates

- What Runtime Hints are and why they are important for GraalVM Native Image.
- The relationship between Spring Runtime Hints and GraalVM's closed-world analysis.
- Implementing `RuntimeHintsRegistrar`.
- Registering reflection hints using `RuntimeHints.reflection()`.
- Registering classpath resources using `RuntimeHints.resources()`.
- Registering JDK dynamic proxies using `RuntimeHints.proxies()`.
- Importing runtime hints using `@ImportRuntimeHints`.
- Performing operations that depend on reflection, resources, and dynamic proxies.
- Testing runtime hint registrations using `RuntimeHintsPredicates`.
- Testing runtime-dependent application behavior.

---

## What Are Runtime Hints?

Runtime Hints are metadata declarations that describe how an application accesses certain features dynamically at runtime.

They are particularly important when building GraalVM Native Images.

Unlike a traditional JVM application, a native executable is built using ahead-of-time compilation. GraalVM analyzes the application and determines which classes, methods, resources, and other elements are required.

However, some application behavior is difficult or impossible to determine through static analysis alone.

Examples include:

- Loading classes dynamically using reflection.
- Accessing resources by their classpath paths.
- Creating JDK dynamic proxies.
- Performing operations that depend on runtime metadata.

Runtime Hints provide additional information to help the native image builder preserve the required application functionality.

---

## Why Runtime Hints Are Necessary

GraalVM Native Image uses a closed-world assumption.

This means that the native image builder needs to understand the application's runtime requirements during compilation.

Consider the following reflective operation:

```java
Class<?> messageClass = Class.forName(SerializableMessage.class.getName());

SerializableMessage message = (SerializableMessage) messageClass.getDeclaredConstructor(String.class)
        .newInstance("Hello from reflection.");
```

A traditional JVM can dynamically locate and instantiate the class.

However, during native image compilation, GraalVM may not automatically recognize every dynamically accessed constructor or method.

Without the necessary metadata, reflective operations can fail in the native executable even though they work correctly on the JVM.

Runtime Hints address this problem by explicitly declaring the required access.

---

## Spring Runtime Hints API

Spring provides the `RuntimeHints` API for registering metadata required by applications.

The main categories demonstrated in this example are:

| API            | Purpose                                                                    |
|----------------|----------------------------------------------------------------------------|
| `reflection()` | Registers reflective access to classes, constructors, methods, and fields. |
| `resources()`  | Registers resources that must be available at runtime.                     |
| `proxies()`    | Registers JDK dynamic proxy interfaces.                                    |

These APIs allow applications to declare their dynamic runtime requirements programmatically.

---

## RuntimeHintsRegistrar

Spring provides the `RuntimeHintsRegistrar` interface for registering runtime hints.

The example implements this interface in:

`config/ApplicationRuntimeHints.java`

```java
public class ApplicationRuntimeHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        registerReflectionHints(hints);
        registerResourceHints(hints);
        registerProxyHints(hints);
    }

}
```

The `registerHints` method receives a `RuntimeHints` instance that can be used to register the metadata required by the application.

The example separates registrations into dedicated methods to make each hint category easier to understand.

---

## Reflection Hints

Reflection allows Java applications to inspect and interact with classes, constructors, and methods at runtime.

For example:

```java
Class<?> messageClass = Class.forNameSerializableMessage.class.getName());

SerializableMessage message = (SerializableMessage) messageClass.getDeclaredConstructor(String.class)
        .newInstance("Hello from reflection.");
```

This operation dynamically loads `SerializableMessage` and invokes its constructor.

To support this operation in a native image, the example registers the required reflection metadata:

```java
private void registerReflectionHints(RuntimeHints hints) {
    hints.reflection().registerType(SerializableMessage.class,
            MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
            MemberCategory.INVOKE_PUBLIC_METHODS);
}
```

### MemberCategory

`MemberCategory` specifies which members of a type should be accessible through reflection.

This example uses:

- `INVOKE_DECLARED_CONSTRUCTORS`: Allows declared constructors to be invoked reflectively.
- `INVOKE_PUBLIC_METHODS`: Allows public methods to be invoked reflectively.

Registering only the required members helps avoid unnecessarily broad reflection metadata.

### Why Reflection Hints Matter

Without the appropriate reflection metadata, GraalVM may exclude members that the application expects to access dynamically.

Registering reflection hints makes those requirements explicit.

---

## Resource Hints

Applications frequently load resources from the classpath.

For example, the application includes:

`src/main/resources/messages/runtime-hints.txt`

```text
Spring Runtime Hints provide metadata that helps GraalVM Native Image
understand application features that require dynamic access at runtime.
```

The service loads this resource using Spring's `ClassPathResource`:

```java
public String getResourceMessage() {
    ClassPathResource resource = new ClassPathResource(RESOURCE_PATH);

    try (var inputStream = resource.getInputStream()) {
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
    } catch (IOException exception) {
        throw new IllegalStateException("Unable to read resource: " + RESOURCE_PATH, exception);
    }
}
```

The resource is registered through:

```java
private void registerResourceHints(RuntimeHints hints) {
    hints.resources().registerPattern("messages/*.txt");
}
```

### Understanding Resource Patterns

The pattern:

```text
messages/*.txt
```

matches text resources under the `messages` directory.

This tells the native image build process that matching resources must be included in the executable.

Resource registration is particularly important when resources are accessed dynamically rather than referenced in a way that static analysis can reliably identify.

---

## JDK Dynamic Proxy Hints

Java supports dynamic proxy creation through `java.lang.reflect.Proxy`.

A JDK dynamic proxy implements one or more interfaces and delegates method invocations to an invocation handler.

The example defines the following interface:

`service/MessageOperations.java`

```java
public interface MessageOperations {

    String getMessage();

}
```

The application creates a dynamic proxy:

```java
MessageOperations target = new MessageService();

MessageOperations proxy = (MessageOperations) Proxy.newProxyInstance(
        MessageOperations.class.getClassLoader(),
        new Class<?>[]{MessageOperations.class},
        (proxyInstance, method, arguments) -> method.invoke(target, arguments)
);

return proxy.getMessage();
```

The proxy delegates method invocations to the actual `MessageService` implementation.

### Registering Proxy Hints

The proxy interfaces are registered through:

```java
private void registerProxyHints(RuntimeHints hints) {
    hints.proxies().registerJdkProxy(MessageOperations.class);
}
```

This tells Spring's AOT infrastructure that the application requires a JDK dynamic proxy implementing `MessageOperations`.

Without the necessary proxy metadata, dynamic proxy creation may fail in a native executable.

### JDK Proxies vs CGLIB Proxies

JDK dynamic proxies operate through interfaces.

CGLIB proxies use generated subclasses.

This example specifically demonstrates JDK dynamic proxies, so the registered metadata describes the interface-based proxy rather than a class-based proxy.

---

## Java Serialization

The example also includes a `SerializableMessage` model:

```java
public class SerializableMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String content;

    public SerializableMessage(String content) {
        this.content = content;
    }

    public String getContent() {
        return content;
    }

}
```

The service demonstrates serializing and deserializing this object using `ObjectOutputStream` and `ObjectInputStream`.

```java
private byte[] serialize(SerializableMessage message) throws IOException {
    try (var outputStream = new ByteArrayOutputStream();
         var objectOutputStream = new ObjectOutputStream(outputStream)) {

        objectOutputStream.writeObject(message);
        return outputStream.toByteArray();
    }
}
```

### Important Note About Serialization Hints

Spring Framework deprecated its dedicated `RuntimeHints.serialization()` API in version 7.0.6 and marked it for removal.

Consequently, this example does not use that deprecated API.

The serialization operation demonstrates Java serialization behavior on the JVM, but the reflection registration should not be interpreted as a replacement for GraalVM serialization metadata.

Native serialization requires its own compatibility considerations and appropriate registration for the target GraalVM version.

---

## Connecting Runtime Hints to the Application

Defining a `RuntimeHintsRegistrar` is not sufficient by itself. The registrar must also be connected to the Spring application.

This example uses `@ImportRuntimeHints`:

```java
@SpringBootApplication
@ImportRuntimeHints(ApplicationRuntimeHints.class)
public class RuntimeHintsApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuntimeHintsApplication.class, args);
    }

}
```

The annotation tells Spring to use `ApplicationRuntimeHints` when processing the application's runtime hints.

The import is provided by:

```java
import org.springframework.context.annotation.ImportRuntimeHints;
```

This integrates custom runtime hint registration with Spring's AOT processing infrastructure.

---

## Runtime Hints Execution Flow

The overall flow of the example can be summarized as:

```text
Spring Application
       |
       v
@ImportRuntimeHints
       |
       v
ApplicationRuntimeHints
       |
       v
RuntimeHintsRegistrar
       |
       +-------------------+
       |                   |
       v                   v
Reflection Hints      Resource Hints
       |                   |
       v                   v
Dynamic Class         Classpath Resource
Access                Registration
       |
       |
       +-------------------+
       |                   |
       v                   v
JDK Proxy Hints       Application Operations
       |
       v
Native Image AOT Processing
       |
       v
GraalVM Native Image
```

The registered metadata helps the native image build process preserve the dynamic behavior required by the application.

---

## Application Endpoints

The example exposes one endpoint:

```text
GET /api/native/runtime-hints/message
```

The `type` query parameter determines which operation is executed.

| Request                                                | Demonstrated behavior                          |
|--------------------------------------------------------|------------------------------------------------|
| `/api/native/runtime-hints/message?type=reflection`    | Creates a message using reflection.            |
| `/api/native/runtime-hints/message?type=resource`      | Loads the classpath resource.                  |
| `/api/native/runtime-hints/message?type=serialization` | Serializes and deserializes a message.         |
| `/api/native/runtime-hints/message?type=proxy`         | Invokes a message through a JDK dynamic proxy. |
| `/api/native/runtime-hints/message`                    | Uses reflection by default.                    |

Unsupported message types return HTTP 400.

The application runs on port `8095`.

---

## Testing Runtime Hints

The example uses Spring Boot testing support, JUnit 5, AssertJ, Mockito, and `MockMvc`.

Testing is organized into four test classes.

### Application Context Testing

`RuntimeHintsApplicationTest` verifies that the Spring application context loads successfully.

It also verifies that the `RuntimeHintsService` and `RuntimeHintsController` beans are available.

### Runtime Hints Registration Testing

`ApplicationRuntimeHintsTest` verifies that the registrar registers the expected metadata.

Spring provides `RuntimeHintsPredicates` for inspecting registered hints.

For example, reflection registration is tested using:

```java
assertThat(RuntimeHintsPredicates.reflection()
        .onType(SerializableMessage.class)
        .withMemberCategory(MemberCategory.INVOKE_DECLARED_CONSTRUCTORS)
        .test(hints)).isTrue();
```

Resource registration is verified using:

```java
assertThat(RuntimeHintsPredicates.resource()
        .forResource("messages/runtime-hints.txt")
        .test(hints)).isTrue();
```

JDK proxy registration is verified using:

```java
assertThat(RuntimeHintsPredicates.proxies()
        .forInterfaces(MessageOperations.class)
        .test(hints)).isTrue();
```

These tests verify the metadata itself rather than merely checking that the registrar executes.

### Service Testing

`RuntimeHintsServiceTest` verifies the behavior of the operations that depend on runtime hints.

It covers:

- Reflective message creation.
- Classpath resource loading.
- Java serialization and deserialization.
- JDK dynamic proxy invocation.

These tests verify the expected JVM behavior of each operation.

### Controller Testing

`RuntimeHintsControllerTest` uses `@WebMvcTest` and `MockMvc` to verify the REST endpoint.

It covers:

- Reflection message requests.
- Resource message requests.
- Serialization message requests.
- Proxy message requests.
- Default message type selection.
- Case-insensitive message type handling.
- Unsupported message type handling.

The unsupported type test also verifies that the controller returns HTTP 400.

---

## Spring AOT Processing

Spring AOT processing prepares application metadata and generates code that can be used during ahead-of-time processing.

This example includes an `aot` Maven profile that invokes Spring Boot's `process-aot` goal.

Run the following command from the repository root:

```bash
mvn -pl 11-graalvm-native/runtime-hints -Paot clean process-classes
```

The generated AOT output can be inspected under:

```text
11-graalvm-native/runtime-hints/target/spring-aot/
```

AOT processing allows Spring to discover and process the runtime hints registered by the application.

It is important to distinguish Spring AOT processing from GraalVM native compilation: generating AOT output does not itself produce a native executable.

---

## Runtime Hints vs Spring AOT

Runtime Hints and Spring AOT are related, but they have different responsibilities.

### Runtime Hints

Runtime Hints describe dynamic application requirements.

Examples include:

- Reflective constructors and methods.
- Classpath resources.
- JDK dynamic proxies.

### Spring AOT

Spring AOT processes the application ahead of time and generates code and metadata needed for optimized execution and native image compatibility.

Conceptually:

```text
Runtime Hints
      |
      v
Dynamic Runtime Metadata
      |
      v
Spring AOT Processing
      |
      v
Generated Application Metadata
      |
      v
GraalVM Native Image Compilation
```

Runtime Hints provide information that Spring's AOT infrastructure can use when preparing the application for native compilation.

---

## Running the Example

From the repository root:

```bash
mvn -pl 11-graalvm-native/runtime-hints spring-boot:run
```

The application starts on port `8095`.

You can test the endpoints using curl:

```bash
curl "http://localhost:8095/api/native/runtime-hints/message?type=reflection"
```

```bash
curl "http://localhost:8095/api/native/runtime-hints/message?type=resource"
```

```bash
curl "http://localhost:8095/api/native/runtime-hints/message?type=serialization"
```

```bash
curl "http://localhost:8095/api/native/runtime-hints/message?type=proxy"
```

---

## Running the Tests

Run all tests from the repository root:

```bash
mvn -pl 11-graalvm-native/runtime-hints test
```

Run a specific test class:

```bash
mvn -pl 11-graalvm-native/runtime-hints \
    -Dtest=ApplicationRuntimeHintsTest test
```

```bash
mvn -pl 11-graalvm-native/runtime-hints \
    -Dtest=RuntimeHintsServiceTest test
```

```bash
mvn -pl 11-graalvm-native/runtime-hints \
    -Dtest=RuntimeHintsControllerTest test
```

---

## Key Takeaways

- Runtime Hints provide metadata describing application features that require dynamic access at runtime.
- GraalVM Native Image uses closed-world analysis to determine which application elements are required.
- Reflection hints register the constructors and methods accessed dynamically.
- Resource hints register classpath resources that must be included in the native executable.
- JDK proxy hints register the interfaces required for dynamic proxy creation.
- `RuntimeHintsRegistrar` provides a programmatic way to register runtime metadata.
- `@ImportRuntimeHints` connects a custom registrar to the Spring application.
- `RuntimeHintsPredicates` makes it possible to test registered metadata.
- Spring AOT processes runtime hints and generates application metadata ahead of time.
- Successful JVM tests and AOT processing do not independently prove that a native executable works correctly.
- Java serialization has separate native-image compatibility considerations and should not be confused with the deprecated Spring serialization hint API.

---

## Next Example

The next example will explore **Build-Time Processing**, focusing on how Spring processes application metadata and generates code ahead of runtime to support optimized application startup and GraalVM Native Image compatibility.
