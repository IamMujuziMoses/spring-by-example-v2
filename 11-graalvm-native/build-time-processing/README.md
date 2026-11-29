# Build-Time Processing

This example demonstrates **custom build-time processing** in Spring using the `BeanFactoryInitializationAotProcessor` extension point.

It focuses on how Spring allows applications to participate in Ahead-of-Time (AOT) processing, inspect bean definitions, and contribute runtime hints that are needed when building GraalVM Native Images.

The example implements a custom AOT processor that identifies a particular application bean and registers reflection hints for a class that is instantiated using Java reflection.

## What This Example Demonstrates

- What build-time processing means in Spring.
- The relationship between Spring AOT and build-time processing.
- The `BeanFactoryInitializationAotProcessor` extension point.
- Inspecting bean definitions during AOT processing.
- Implementing `BeanFactoryInitializationAotContribution`.
- Registering reflection hints through `GenerationContext`.
- Discovering custom AOT processors through `META-INF/spring/aot.factories`.
- Generating reflection metadata during Spring AOT processing.
- Testing custom AOT processor behavior.
- Verifying generated AOT output.

---

## What Is Build-Time Processing?

Build-time processing is the process of performing certain application analysis and preparation tasks during the build rather than postponing all processing until application startup.

Spring supports Ahead-of-Time processing to analyze an application context and generate code and metadata that can be used when the application runs.

This is particularly important for GraalVM Native Images because native compilation requires information about application behavior that would otherwise depend on dynamic runtime features.

A simplified flow looks like:

```text
Application Source Code
        │
        ▼
Spring AOT Processing
        │
        ▼
Custom AOT Processors
        │
        ▼
Application Analysis
        │
        ▼
Generated Code and Metadata
        │
        ▼
Application Build
        │
        ▼
Runtime or Native Executable
```

Custom processors allow application developers and library authors to contribute additional information to this process.

---

## Spring AOT

Spring AOT prepares an application for execution by analyzing its application context and generating application-specific code and metadata.

Some of the information generated during AOT processing includes:

- Optimized bean definitions.
- Application context initialization code.
- Runtime hints.
- Reflection metadata.
- Resource metadata.
- Proxy-related metadata.

Without AOT processing, Spring performs much of its application context preparation dynamically at runtime.

With AOT processing, some of that work can be performed ahead of time.

Conceptually:

### Traditional Runtime Processing

```text
Application Starts
       │
       ▼
Spring Application Context
       │
       ▼
Bean Definition Processing
       │
       ▼
Application Initialization
       │
       ▼
Application Ready
```

### AOT Processing

```text
Build
 │
 ▼
Spring AOT Processing
 │
 ▼
Generated Application Code
 │
 ▼
Generated Runtime Hints
 │
 ▼
Application Compilation
 │
 ▼
Application Starts
```

AOT processing does not eliminate the Spring application context or dependency injection. It moves certain processing activities to the build phase and generates information that Spring can use later.

---

## Custom AOT Processing

Spring provides extension points that allow custom processing to participate in the AOT lifecycle.

This example uses:

```java
BeanFactoryInitializationAotProcessor
```

This interface allows an implementation to inspect the application bean factory during AOT processing.

It can return a `BeanFactoryInitializationAotContribution` that contributes generated code or runtime hints.

The general structure is:

```java
public class MessageAotProcessor implements BeanFactoryInitializationAotProcessor {

    @Override
    public BeanFactoryInitializationAotContribution processAheadOfTime(ConfigurableListableBeanFactory beanFactory) {

        // Inspect the application bean factory.

        return (generationContext, beanFactoryInitializationCode) -> {
            // Contribute generated code or runtime hints.
        };
    }
}
```

The processor does not need to instantiate application beans to inspect their definitions.

This is useful because AOT processing should analyze the application context without unnecessarily triggering application runtime behavior.

---

## BeanFactoryInitializationAotProcessor

The `BeanFactoryInitializationAotProcessor` interface provides the following method:

```java
BeanFactoryInitializationAotContribution processAheadOfTime(ConfigurableListableBeanFactory beanFactory);
```

The method receives a `ConfigurableListableBeanFactory`.

This gives the processor access to bean definitions registered in the application context.

The processor can inspect:

- Registered bean definitions.
- Bean names.
- Bean class names.
- Bean definition metadata.
- Other information available through the bean factory.

It can then decide whether it needs to contribute additional AOT information.

If no contribution is necessary, it can return `null`.

If a contribution is required, it returns a `BeanFactoryInitializationAotContribution`.

---

## BeanFactoryInitializationAotContribution

A `BeanFactoryInitializationAotContribution` represents additional work that should be performed during AOT generation.

It is returned by the processor when it identifies something that requires additional processing.

The contribution receives:

```java
GenerationContext generationContext
```

and:

```java
BeanFactoryInitializationCode beanFactoryInitializationCode
```

The `GenerationContext` provides access to the infrastructure used during code generation and runtime hint registration.

This example uses it to register reflection hints.

Conceptually:

```text
BeanFactoryInitializationAotProcessor
                 │
                 ▼
       Inspect Bean Definitions
                 │
                 ▼
       Return AOT Contribution
                 │
                 ▼
       GenerationContext
                 │
                 ▼
          Runtime Hints
                 │
                 ▼
       Generated Metadata
```

---

## BuildTimeMessage

`BuildTimeMessage` is a simple class representing a message created through Java reflection.

```java
public record BuildTimeMessage(String content) {

}
```

The class provides:

- A constructor that accepts a `String`.
- A `getContent()` method that returns the message.

The example uses reflection to instantiate this class rather than creating it directly through a constructor call.

This gives the custom AOT processor a concrete reason to register reflection hints.

---

## BuildTimeProcessingService

The service creates a `BuildTimeMessage` reflectively.

```java
@Service
public class BuildTimeProcessingService {

    public String getMessage() {
        try {
            Class<?> messageClass = Class.forName(BuildTimeMessage.class.getName());

            BuildTimeMessage message = (BuildTimeMessage) messageClass.getDeclaredConstructor(String.class)
                    .newInstance("Hello! Welcome to Spring Build-Time Processing.");

            return message.getContent();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create the message reflectively.", exception);
        }
    }
}
```

The service performs three reflective operations:

1. Loads the class using `Class.forName()`.
2. Retrieves its constructor using `getDeclaredConstructor()`.
3. Creates an instance using `newInstance()`.

It then invokes `getContent()` on the resulting object.

These operations demonstrate why reflection hints are important when preparing applications for GraalVM Native Image.

---

## Why Reflection Hints Are Needed

Java reflection allows an application to inspect and interact with classes dynamically.

For example:

```java
Class<?> messageClass = Class.forName(BuildTimeMessage.class.getName());
```

This loads a class using its name rather than a direct class reference.

In a traditional JVM application, the JVM can generally resolve such reflective operations using runtime class information.

GraalVM Native Image uses a closed-world assumption during native compilation. It needs to know which dynamically accessed classes, constructors, methods, and other members may be required at runtime.

Without the necessary metadata, reflective operations can fail in a native executable even if they work correctly on the JVM.

Spring Runtime Hints provide metadata that helps address this limitation.

---

## MessageAotProcessor

The central component of this example is `MessageAotProcessor`.

It implements:

```java
BeanFactoryInitializationAotProcessor
```

Its responsibility is to inspect the application bean factory and register reflection hints for `BuildTimeMessage`.

The processor first checks whether the target service bean exists:

```java
if (!beanFactory.containsBeanDefinition(SERVICE_BEAN_NAME)) {
    return null;
}
```

It then retrieves the bean definition and checks its class name:

```java
String beanClassName = beanFactory.getBeanDefinition(SERVICE_BEAN_NAME).getBeanClassName();

if (!BuildTimeProcessingService.class.getName().equals(beanClassName)) {
    return null;
}
```

This ensures that the processor only contributes hints when the expected service bean is registered.

If the bean definition matches, the processor returns an AOT contribution:

```java
return (generationContext, beanFactoryInitializationCode) -> registerReflectionHints(generationContext);
```

The contribution is applied during AOT processing.

---

## Registering Reflection Hints

The processor registers the required reflection hints through `GenerationContext`.

```java
private void registerReflectionHints(GenerationContext generationContext) {
    generationContext.getRuntimeHints().reflection().registerType(BuildTimeMessage.class,
            MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
            MemberCategory.INVOKE_PUBLIC_METHODS);
}
```

The registration specifies two member categories.

### `INVOKE_DECLARED_CONSTRUCTORS`

This allows the application to invoke declared constructors reflectively.

The example needs this because it uses:

```java
getDeclaredConstructor(String.class).newInstance(...)
```

### `INVOKE_PUBLIC_METHODS`

This allows the application to invoke public methods reflectively.

The example needs this because it accesses:

```java
message.getContent()
```

The registered hints contribute metadata that can be used during native-image compilation.

---

## Registering the Custom AOT Processor

Spring needs to discover the custom processor before it can execute it.

This example registers the processor through:

```text
src/main/resources/META-INF/spring/aot.factories
```

The file contains:

```properties
org.springframework.beans.factory.aot.BeanFactoryInitializationAotProcessor=\
com.springbyexample.v2.buildtimeprocessing.aot.MessageAotProcessor
```

The key identifies the AOT processor extension point.

The value identifies the custom implementation.

This allows Spring to discover `MessageAotProcessor` during AOT processing.

Without this registration, the processor would not automatically participate in the AOT lifecycle simply because its class exists in the application.

---

## Why the Processor Does Not Instantiate Beans

The processor uses:

```java
beanFactory.getBeanDefinition(SERVICE_BEAN_NAME)
```

rather than:

```java
beanFactory.getBean(SERVICE_BEAN_NAME)
```

These operations have different purposes.

`getBeanDefinition()` retrieves metadata describing a bean.

`getBean()` retrieves the actual bean instance and may trigger its creation.

During AOT processing, inspecting bean definitions is preferable when the processor only needs metadata.

This avoids unnecessarily instantiating application beans while the application context is being prepared for AOT generation.

---

## Build-Time Processing Flow

The complete flow in this example is:

```text
Spring AOT Processing Starts
           │
           ▼
Spring Discovers aot.factories
           │
           ▼
MessageAotProcessor Is Loaded
           │
           ▼
BeanFactoryInitializationAotProcessor
           │
           ▼
Inspect Bean Definitions
           │
           ▼
Find BuildTimeProcessingService
           │
           ▼
Return AOT Contribution
           │
           ▼
Register BuildTimeMessage Reflection Hints
           │
           ▼
Spring Generates AOT Metadata
           │
           ▼
Metadata Is Available for Native Compilation
```

This demonstrates how custom processing can contribute application-specific information to Spring's AOT generation process.

---

## Exposing the Example Through an HTTP Endpoint

The example exposes a simple endpoint:

```text
GET /api/native/build-time-processing/message
```

The controller delegates to `BuildTimeProcessingService`:

```java
@GetMapping("/message")
public String getMessage() {
    return buildTimeProcessingService.getMessage();
}
```

The expected response is:

```text
Hello! Welcome to Spring Build-Time Processing.
```

The endpoint provides a simple way to verify that the application can execute the reflective message creation logic.

---

## Testing Build-Time Processing

The example uses Spring Boot testing support, JUnit 5, AssertJ, Mockito, and `MockMvc`.

### MessageAotProcessorTest

This test class verifies the custom AOT processor.

It covers:

- Returning a contribution when the target bean exists.
- Returning `null` when the target bean does not exist.
- Returning `null` when the target bean has a different type.
- Registering reflection hints when the contribution is applied.
- Verifying the registered constructor.
- Verifying the registered public method.

The test creates a bean factory and registers a bean definition:

```java
DefaultListableBeanFactory beanFactory = new DefaultListableBeanFactory();
RootBeanDefinition beanDefinition = new RootBeanDefinition();

beanDefinition.setBeanClassName(BuildTimeProcessingService.class.getName());
beanFactory.registerBeanDefinition("buildTimeProcessingService",beanDefinition);
```

It then invokes the processor:

```java
BeanFactoryInitializationAotContribution contribution = processor.processAheadOfTime(beanFactory);
```

The test applies the contribution to a `GenerationContext` and verifies the resulting runtime hints.

This tests the processor's behavior independently of a complete AOT build.

### BuildTimeProcessingServiceTest

This test verifies that the service successfully creates a message using reflection.

Expected response:

```text
Hello! Welcome to Spring Build-Time Processing.
```

### BuildTimeProcessingControllerTest

This test uses `@WebMvcTest` and `MockMvc` to verify the HTTP endpoint.

It checks:

- The endpoint is accessible.
- The response status is HTTP 200.
- The response body contains the expected message.

### BuildTimeProcessingApplicationTest

This test uses `@SpringBootTest` to verify that the application context loads successfully.

It also verifies that the service and controller beans are available.

---

## Running the Example

From the repository root:

```bash
mvn -pl 11-graalvm-native/build-time-processing spring-boot:run
```

The application starts on port `8096`.

Access the endpoint:

```bash
curl http://localhost:8096/api/native/build-time-processing/message
```

Expected response:

```text
Hello! Welcome to Spring Build-Time Processing.
```

---

## Running the Tests

Run the tests from the module:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 11-graalvm-native/build-time-processing test
```

---

## Running Spring AOT Processing

The module provides an optional Maven profile named `aot`.

The profile configures the Spring Boot Maven Plugin to execute the `process-aot` goal during the `process-classes` phase.

Run:

```bash
mvn -pl 11-graalvm-native/build-time-processing -Paot clean process-classes
```

This triggers Spring AOT processing and allows the registered `MessageAotProcessor` to participate in the build.

The profile is optional so that ordinary compilation and test builds do not automatically execute AOT processing.

---

## Inspecting Generated AOT Output

After AOT processing, inspect:

```text
11-graalvm-native/build-time-processing/target/spring-aot/main/
```

The generated output includes application-specific AOT sources and resources.

To list generated files:

```bash
find 11-graalvm-native/build-time-processing/target/spring-aot/main/ -type f
```

To search for the message class in generated output:

```bash
grep -R -n "BuildTimeMessage" \
    11-graalvm-native/build-time-processing/target/spring-aot/main/
```

Pay particular attention to the generated runtime hints and reflection metadata.

The important thing to verify is that the metadata includes the `BuildTimeMessage` type and the reflective members registered by the custom processor.

Generated output is produced by the AOT build. It should not be confused with the original application source code.

---

## Spring AOT vs Custom Build-Time Processing

These concepts are related but not identical.

| Spring AOT                                        | Custom Build-Time Processing                     |
|---------------------------------------------------|--------------------------------------------------|
| Analyzes the application context ahead of time.   | Extends the AOT processing lifecycle.            |
| Generates application-specific code and metadata. | Contributes additional code or metadata.         |
| Provides the infrastructure for AOT generation.   | Uses Spring AOT extension points.                |
| Can generate runtime hints.                       | Can register application-specific runtime hints. |

Spring AOT provides the processing infrastructure.

Custom AOT processors allow applications and libraries to contribute additional processing to that infrastructure.

---

## Build-Time Processing vs Runtime Hints

The previous Runtime Hints example demonstrated direct registration through a `RuntimeHintsRegistrar`.

This example demonstrates a different approach.

### Runtime Hints Registrar

A `RuntimeHintsRegistrar` registers hints directly:

```java
public class ApplicationRuntimeHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        hints.reflection().registerType(BuildTimeMessage.class,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
    }
}
```

### Custom AOT Processor

A custom AOT processor can inspect the application bean factory and decide whether to contribute hints:

```java
return (generationContext, beanFactoryInitializationCode) ->
        generationContext.getRuntimeHints().reflection().registerType(BuildTimeMessage.class,
                MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
```

The main difference is that the custom processor can make its contribution conditional on information discovered during AOT processing.

---

## Important Limitations

This example intentionally focuses on a simple custom AOT processor.

It does not cover:

- Implementing custom generated Java source code.
- Implementing custom bean registration.
- Complex bean definition analysis.
- Conditional processing across multiple application modules.
- Resource hint registration through a custom processor.
- Proxy hint registration through a custom processor.
- Full GraalVM Native Image compilation.
- Native executable testing.
- Native image performance comparisons.

The example demonstrates how custom AOT processing can contribute reflection metadata. It does not attempt to implement a complete native-image build pipeline.

Also, successful JVM tests do not prove that reflective operations will work in a native executable. Native compilation and execution require separate verification.

---

## Key Takeaways

- Spring AOT performs application analysis and preparation during the build.
- `BeanFactoryInitializationAotProcessor` provides an extension point for custom build-time processing.
- A custom processor can inspect bean definitions without instantiating application beans.
- `BeanFactoryInitializationAotContribution` represents additional work performed during AOT generation.
- `GenerationContext` provides access to runtime hints and code generation infrastructure.
- Reflection hints describe dynamically accessed classes and members.
- `META-INF/spring/aot.factories` allows Spring to discover custom AOT processors.
- Custom processors can conditionally contribute metadata based on application bean definitions.
- Spring AOT processing and GraalVM Native Image compilation are separate stages.
- JVM tests and AOT processing should be complemented by native-image testing when native compatibility must be verified.

---

## Next Example

The next example will explore **Native Testing** in Spring, including testing applications compiled as GraalVM native executables and understanding the differences between JVM-based tests and native-image tests.
