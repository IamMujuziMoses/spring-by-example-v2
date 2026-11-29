# Resource Configuration

This example demonstrates **resource configuration for GraalVM Native Image using Spring Runtime Hints**.

It focuses on how Spring applications access classpath resources, why dynamically accessed resources may not be available in a GraalVM Native Image by default, and how Spring's resource hints declare the resources that must be included during native image compilation.

The example uses text files stored in the application's classpath and loads them dynamically through Spring's `ResourceLoader`.

## What This Example Demonstrates

- What classpath resources are and how applications access them.
- Loading resources using Spring's `ResourceLoader`.
- Working with Spring's `Resource` abstraction.
- Reading resource contents using `InputStream`.
- Understanding resource access in GraalVM Native Image.
- Why dynamically accessed resources may be omitted during native image compilation.
- Registering resource hints using `RuntimeHints`.
- Implementing `RuntimeHintsRegistrar`.
- Registering resource patterns using `registerPattern()`.
- Importing runtime hints using `@ImportRuntimeHints`.
- Testing resource hint registrations using `RuntimeHintsPredicates`.
- Testing resource loading and exception handling.
- Running Spring AOT processing.

---

## What Are Classpath Resources?

Classpath resources are files packaged with an application and made available through its classpath.

They are commonly used for:

- Application configuration.
- Templates.
- Static data files.
- Message definitions.
- SQL scripts.
- Certificates and other application resources.

In a Spring Boot application, resources are typically placed under:

```text
src/main/resources/
```

During the build, Maven copies these files into the application's output directory and packages them into the resulting JAR.

For example:

```text
src/main/resources/
    ├── application.yml
    └── messages/
        ├── greeting.txt
        └── welcome.txt
```

The application can access these resources at runtime without referring to their original source directory.

---

## Resources Used in This Example

This example contains two message resources.

### greeting.txt

Location:

```text
src/main/resources/messages/greeting.txt
```

Contents:

```text
Hello! Welcome to GraalVM Resource Configuration.
```

### welcome.txt

Location:

```text
src/main/resources/messages/welcome.txt
```

Contents:

```text
Welcome! This example demonstrates classpath resource configuration.
```

The application loads one of these resources depending on the requested message type.

This provides a simple way to demonstrate dynamic resource access.

---

## Accessing Resources with Spring

Spring provides the `Resource` abstraction to represent resources from different locations.

Instead of depending directly on a particular resource implementation, application code can work with the common `Resource` interface.

Spring also provides `ResourceLoader`, which locates resources using a resource location.

For example:

```java
Resource resource = resourceLoader.getResource("classpath:messages/greeting.txt");
```

The `classpath:` prefix tells Spring to locate the resource on the application's classpath.

Other resource location prefixes include:

- `file:` for filesystem resources.
- `https:` and `http:` for URL-based resources.
- `classpath:` for classpath resources.

The exact resource implementation depends on the location being accessed.

---

## MessageResourceService

The example uses `MessageResourceService` to load and read the message resources.

The service receives a `ResourceLoader` through constructor injection:

```java
@Service
public class MessageResourceService {

    private static final String RESOURCE_LOCATION = "classpath:messages/";

    private final ResourceLoader resourceLoader;

    public MessageResourceService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }
}
```

Spring automatically provides a `ResourceLoader` implementation that can locate resources from the application's classpath and other supported locations.

### Selecting a Resource

The service accepts a message type:

```java
public String getMessage(String type) {
    if (!"Greeting".equals(type) && !"Welcome".equals(type)) {
        throw new IllegalArgumentException("Unsupported message type: " + type);
    }

    String resourcePath = RESOURCE_LOCATION + type.toLowerCase() + ".txt";

    return readResource(resourcePath);
}
```

The method validates the requested type before constructing the resource location.

For example:

| Requested Type | Resource Location                 |
|----------------|-----------------------------------|
| `Greeting`     | `classpath:messages/greeting.txt` |
| `Welcome`      | `classpath:messages/welcome.txt`  |

This validation ensures that callers can only select the supported message resources.

### Reading a Resource

The service uses a separate method to read the resource:

```java
String readResource(String resourcePath) {
    Resource resource = resourceLoader.getResource(resourcePath);

    if (!resource.exists()) {
        throw new IllegalStateException("Resource not found: " + resourcePath);
    }

    try (InputStream inputStream = resource.getInputStream()) {
        return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
    } catch (IOException exception) {
        throw new IllegalStateException("Unable to read resource: " + resourcePath, exception);
    }
}
```

There are several important operations here.

**1. Locate the resource**

```java
Resource resource = resourceLoader.getResource(resourcePath);
```

The `ResourceLoader` resolves the supplied location and returns a `Resource` representation.

**2. Check whether the resource exists**

```java
if (!resource.exists()) {
    throw new IllegalStateException("Resource not found: " + resourcePath);
}
```

The service checks whether the requested resource exists before attempting to read it.

**3. Open the resource**

```java
InputStream inputStream = resource.getInputStream();
```

The input stream provides access to the resource contents.

**4. Read the contents**

```java
inputStream.readAllBytes()
```

This reads all available bytes from the stream.

**5. Decode the contents**

```java
new String(inputStream.readAllBytes(), StandardCharsets.UTF_8)
```

The bytes are converted into a string using UTF-8 encoding.

**6. Trim whitespace**

```java
.trim()
```

Leading and trailing whitespace is removed from the resulting string.

**7. Close the input stream**

The `try-with-resources` statement ensures that the input stream is closed automatically, including when an exception occurs.

---

## Why Resource Configuration Matters in GraalVM Native Image

Traditional JVM applications and GraalVM Native Images handle application resources differently.

When an application runs on the JVM, resources packaged in the application's JAR are generally accessible through the classpath.

GraalVM Native Image uses ahead-of-time analysis to determine which application components and resources are needed at runtime.

It does not necessarily include every resource found in the application's dependencies or classpath.

Resources accessed dynamically may not be discovered during static analysis.

For example:

```java
String resourcePath = "classpath:messages/" + type.toLowerCase() + ".txt";

Resource resource = resourceLoader.getResource(resourcePath);
```

The resource path is constructed dynamically.

A static analysis tool may not be able to determine every possible resource location from this expression.

As a result, a resource that works correctly on the JVM might not be available in the native executable unless it is explicitly registered or otherwise discovered.

This is why resource configuration is important.

---

## JVM Resource Access vs Native Image Resource Access

### JVM Execution

```text
Application Starts
       │
       ▼
ResourceLoader
       │
       ▼
Classpath
       │
       ▼
Locate Resource
       │
       ▼
Read Resource Contents
```

The application accesses the resource from the classpath.

### Native Image Execution

```text
Application Source
       │
       ▼
Ahead-of-Time Analysis
       │
       ▼
Resource Discovery
       │
       ▼
Native Image Compilation
       │
       ▼
Resources Included in Image
       │
       ▼
Native Executable
```

Resources that are not discovered or explicitly configured may be unavailable at runtime.

---

## What Are Resource Hints?

Spring Runtime Hints provide a mechanism for declaring runtime requirements that may not be discoverable through static analysis.

Resource hints specifically describe resources that an application needs at runtime.

They can be used to register:

- Individual resource files.
- Resource patterns.
- Resources from application packages.
- Resources required by third-party libraries.

For this example, resource hints declare that all `.txt` files inside the `messages` directory must be available at runtime.

This allows Spring's AOT infrastructure to incorporate those requirements into the native image metadata.

---

## Implementing RuntimeHintsRegistrar

The example defines `MessageResourceHints`, which implements Spring's `RuntimeHintsRegistrar` interface.

```java
public class MessageResourceHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        hints.resources().registerPattern("messages/*.txt");
    }
}
```

The `registerHints()` method receives:

- `RuntimeHints hints`: The registry used to declare runtime requirements.
- `ClassLoader classLoader`: The class loader associated with the hint registration process.

The important statement is:

```java
hints.resources().registerPattern("messages/*.txt");
```

It registers a resource pattern with Spring's runtime hints infrastructure.

### Understanding `registerPattern()`

The `registerPattern()` method accepts a pattern describing the resources that should be registered.

In this example:

```java
"messages/*.txt"
```

The pattern matches:

```text
messages/greeting.txt
messages/welcome.txt
```

This is more convenient than registering each resource individually when they share a common naming pattern.

The pattern is a classpath resource pattern, not an operating system filesystem path.

### Registering Individual Resources

It is also possible to register individual resources:

```java
hints.resources().registerPattern("messages/greeting.txt");
hints.resources().registerPattern("messages/welcome.txt");
```

However, this example uses a single pattern because both resources follow the same naming convention.

The choice between registering individual resources and registering a pattern depends on the application's resource organization.

---

## Importing Runtime Hints

Defining a `RuntimeHintsRegistrar` implementation does not automatically register its hints.

The application must connect the registrar to Spring's AOT infrastructure.

This example uses `@ImportRuntimeHints` on the main application class:

```java
@SpringBootApplication
@ImportRuntimeHints(MessageResourceHints.class)
public class ResourceConfigurationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResourceConfigurationApplication.class, args);
    }
}
```

The annotation imports `MessageResourceHints` so that Spring can invoke its `registerHints()` method during AOT processing.

This makes the declared resource requirements available to Spring's AOT infrastructure.

---

## Resource Hints Registration Flow

The relationship between the application and its resource hints looks like this:

```text
ResourceConfigurationApplication
             │
             ▼
    @ImportRuntimeHints
             │
             ▼
     MessageResourceHints
             │
             ▼
      RuntimeHintsRegistrar
             │
             ▼
       registerHints()
             │
             ▼
       Resource Hints
             │
             ▼
   Native Image Resource Metadata
```

The resource hints declare which resources need to be available in the native executable.

They do not change how the service reads resources. The service continues to use Spring's `ResourceLoader` and `Resource` abstractions.

---

## Resource Hints vs Reflection Hints

The previous Reflection example demonstrated registering reflective access to Java classes and members.

This example focuses on registering classpath resources.

Both use Spring Runtime Hints, but they serve different purposes.

| Reflection Hints                                      | Resource Hints                                              |
|-------------------------------------------------------|-------------------------------------------------------------|
| Register reflective access to types and members.      | Register resources required at runtime.                     |
| Describe constructors, methods, and fields.           | Describe resource files and patterns.                       |
| Use `hints.reflection()`.                             | Use `hints.resources()`.                                    |
| Use `MemberCategory` to describe access requirements. | Use resource patterns or individual resource registrations. |

For example, reflection hints can be registered using:

```java
hints.reflection().registerType(
        GreetingMessage.class,
        MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
        MemberCategory.INVOKE_PUBLIC_METHODS);
```

Resource hints are registered using:

```java
hints.resources().registerPattern("messages/*.txt");
```

Both mechanisms help provide runtime metadata that may not be discovered automatically during native image analysis.

---

## Testing Resource Configuration

The example uses Spring Boot's testing support and JUnit 5 to verify resource loading, resource hint registration, controller behavior, and application configuration.

The tests are organized into four classes:

- `MessageResourceServiceTest`
- `MessageResourceHintsTest`
- `ResourceControllerTest`
- `ResourceConfigurationApplicationTest`

### Testing Resource Loading

`MessageResourceServiceTest` verifies that the service can load both message resources.

For example:

```java
assertThat(messageResourceService.getMessage("Greeting"))
        .isEqualTo("Hello! Welcome to GraalVM Resource Configuration.");
```

And:

```java
assertThat(messageResourceService.getMessage("Welcome"))
        .isEqualTo("Welcome! This example demonstrates classpath resource configuration.");
```

These tests verify that the service locates the expected classpath resources and returns their contents.

### Testing Unsupported Resource Types

The service only supports `Greeting` and `Welcome`.

An unsupported type should result in an `IllegalArgumentException`.

```java
assertThatThrownBy(() -> messageResourceService.getMessage("Unknown"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Unsupported message type: Unknown");
```

This verifies that the service does not construct resource paths for unsupported message types.

### Testing Missing Resources

The service also checks whether a resource exists before attempting to read it.

The test verifies that a missing resource results in an `IllegalStateException`.

```java
String resourcePath = "classpath:messages/missing.txt";

assertThatThrownBy(() -> messageResourceService.readResource(resourcePath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Resource not found: " + resourcePath);
```

This tests the missing-resource branch independently of the supported message types.

### Testing Resource Content Trimming

The service removes leading and trailing whitespace from resource contents.

The test uses a controlled resource loader and resource to provide content containing whitespace:

```java
given(resource.getInputStream()).willReturn(
        new ByteArrayInputStream(
                "  Hello Resource  \n".getBytes(StandardCharsets.UTF_8)));
```

It then verifies that the service returns:

```text
Hello Resource
```

This ensures that the resource-reading behavior is consistent regardless of surrounding whitespace.

### Testing IOException Handling

The service wraps `IOException` in an `IllegalStateException`.

The test simulates a resource that exists but throws an exception when its input stream is opened:

```java
IOException cause = new IOException("Unable to access resource");

given(resource.exists()).willReturn(true);
willThrow(cause).given(resource).getInputStream();
```

It then verifies the exception:

```java
assertThatThrownBy(() -> service.readResource(resourcePath))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Unable to read resource: " + resourcePath)
        .hasCause(cause);
```

This is important because the missing-resource test does not exercise the `IOException` handling branch.

The two tests verify different failure scenarios:

- A resource does not exist.
- A resource exists but cannot be read.

### Testing Runtime Hints

`MessageResourceHintsTest` verifies that the resource pattern has been registered.

The test creates a `RuntimeHints` instance and invokes the registrar:

```java
RuntimeHints hints = new RuntimeHints();

new MessageResourceHints().registerHints(
        hints,
        getClass().getClassLoader());
```

It then checks both resources:

```java
assertThat(RuntimeHintsPredicates.resource()
        .forResource("messages/greeting.txt")
        .test(hints))
        .isTrue();

assertThat(RuntimeHintsPredicates.resource()
        .forResource("messages/welcome.txt")
        .test(hints))
        .isTrue();
```

These assertions verify that the registered pattern covers the two resources required by the application.

### Testing the REST Controller

`ResourceControllerTest` uses `@WebMvcTest` and `MockMvc` to test the HTTP endpoint independently of the resource-loading implementation.

The tests verify:

- Explicitly requesting the Greeting message.
- Explicitly requesting the Welcome message.
- Using Greeting when the `type` parameter is omitted.

The service is mocked using `@MockitoBean` so that the controller tests focus on request handling and response behavior.

### Testing the Application Context

`ResourceConfigurationApplicationTest` uses `@SpringBootTest` to verify that the application context loads successfully.

It checks that:

- The application context is available.
- `MessageResourceService` is registered as a Spring bean.
- `ResourceController` is registered as a Spring bean.

This verifies the application's Spring configuration and component registration.

---

## Spring AOT and Resource Hints

Spring AOT processing prepares an application for ahead-of-time execution by analyzing the application context and generating application-specific code and metadata.

Runtime hints complement this process by declaring requirements that may not be discoverable through static analysis.

For this example, Spring can discover the `MessageResourceHints` registrar through `@ImportRuntimeHints` and process the declared resource pattern.

The AOT processing command is:

```bash
mvn -pl 11-graalvm-native/resource-configuration -Paot clean process-classes
```

This runs Spring Boot's `process-aot` goal.

It is important to distinguish between AOT processing and native image compilation:

- AOT processing generates application-specific code and metadata ahead of time.
- Native image compilation uses the generated information and other build inputs to produce a native executable.

Running the AOT command alone does not produce a native executable.

---

## Running the Example

From the repository root:

```bash
mvn -pl 11-graalvm-native/resource-configuration spring-boot:run
```

The application starts on port `8094`.

The resource endpoint is available at:

```text
http://localhost:8094/api/native/resources/message
```

### Greeting Message

```bash
curl "http://localhost:8094/api/native/resources/message?type=Greeting"
```

Expected response:

```text
Hello! Welcome to GraalVM Resource Configuration.
```

### Welcome Message

```bash
curl "http://localhost:8094/api/native/resources/message?type=Welcome"
```

Expected response:

```text
Welcome! This example demonstrates classpath resource configuration.
```

### Default Message

When no type is supplied, the controller uses `Greeting` as the default.

```bash
curl "http://localhost:8094/api/native/resources/message"
```

Expected response:

```text
Hello! Welcome to GraalVM Resource Configuration.
```

---

## Running the Tests

Run the tests from the module:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 11-graalvm-native/resource-configuration test
```

To run only the resource service tests:

```bash
mvn -pl 11-graalvm-native/resource-configuration \
    -Dtest=MessageResourceServiceTest test
```

To run only the resource hints tests:

```bash
mvn -pl 11-graalvm-native/resource-configuration \
    -Dtest=MessageResourceHintsTest test
```

---

## Running Spring AOT Processing

To execute Spring AOT processing:

```bash
mvn -pl 11-graalvm-native/resource-configuration -Paot clean process-classes
```

This generates AOT-related sources and metadata under the module's `target` directory.

The generated output can be inspected to understand how Spring processes the application and its registered runtime hints.

A successful AOT processing run does not, by itself, prove that a native executable contains and can read the resources. That requires a native image build and execution test.

---

## Key Takeaways

- Classpath resources are files packaged with an application and made available at runtime.
- Spring's `Resource` abstraction provides a common way to represent resources.
- `ResourceLoader` locates resources from different supported locations.
- The `classpath:` prefix identifies classpath resources.
- Dynamically accessed resources may not be discovered during GraalVM Native Image analysis.
- Spring Runtime Hints provide a mechanism for declaring resources required at runtime.
- `RuntimeHintsRegistrar` allows applications to register runtime requirements programmatically.
- `hints.resources().registerPattern()` registers a pattern of resources.
- `@ImportRuntimeHints` connects a runtime hints registrar to the Spring application.
- `RuntimeHintsPredicates` can verify resource registrations in tests.
- Resource loading and resource registration are separate responsibilities.
- Spring AOT processing and native image compilation are related but distinct steps.

---

## Next Example

The next example will explore **Runtime Hints** in Spring, including how to register reflection, resource, and other runtime requirements programmatically for GraalVM Native Image compatibility.
