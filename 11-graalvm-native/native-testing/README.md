# Native Testing

This example demonstrates **native testing** in Spring Boot applications using GraalVM Native Image.

It focuses on how Spring Boot tests can be processed ahead of time and executed as a native executable rather than running exclusively on the JVM.

The example uses a simple Spring Boot REST application to demonstrate the difference between ordinary JVM-based testing and native testing.

## What This Example Demonstrates

- What native testing means in the context of GraalVM Native Image.
- The difference between JVM testing and native testing.
- Spring Boot test support for GraalVM Native Image.
- Spring AOT processing for test contexts.
- The `process-test-aot` Maven goal.
- The GraalVM Native Build Tools Maven plugin.
- Executing Spring Boot integration tests as a native executable.
- Verifying application behavior in both JVM and native environments.

---

## What Is Native Testing?

Native testing is the process of executing tests against code compiled into a native executable rather than running the tests on the JVM.

In a conventional Spring Boot application, tests execute on the JVM.

With GraalVM Native Image, application code and the required runtime components are compiled ahead of time into a platform-specific executable.

Native testing extends this approach to the test suite itself.

Instead of relying exclusively on JVM-based test execution, the test suite can be compiled and executed as a native image.

Conceptually:

### JVM Testing

```text
Test Source Code
       │
       ▼
Java Compiler
       │
       ▼
Compiled Test Classes
       │
       ▼
JVM
       │
       ▼
Test Execution
```

### Native Testing

```text
Test Source Code
       │
       ▼
Java Compiler
       │
       ▼
Compiled Test Classes
       │
       ▼
Spring Test AOT Processing
       │
       ▼
Native Image Compilation
       │
       ▼
Native Test Executable
       │
       ▼
Test Execution
```

The important difference is that native testing exercises the test suite in a native runtime environment.

---

## JVM Testing vs Native Testing

Spring Boot applications can be tested in different execution environments.

### JVM Testing

JVM testing is the conventional approach.

The application and tests execute on a Java Virtual Machine.

```bash
mvn test
```

This approach is useful during normal development because it provides a relatively fast feedback cycle.

### Native Testing

Native testing compiles the test suite into a native executable and executes it.

```bash
mvn -Pnative-test test
```

This verifies that the application and its test infrastructure work in the native environment.

Native testing is particularly useful for identifying issues related to:

- Reflection.
- Dynamic class loading.
- Resource access.
- Proxy generation.
- Runtime initialization.
- Framework features that require additional native configuration.

These are important considerations because native executables have different runtime constraints from ordinary JVM applications.

---

## Spring AOT Processing for Tests

Spring AOT processing prepares application components and test contexts ahead of time.

For native testing, Spring Boot provides the `process-test-aot` Maven goal.

```bash
mvn spring-boot:process-test-aot
```

This goal processes the test application contexts and generates the necessary AOT contributions.

Conceptually:

```text
Spring Test Configuration
          │
          ▼
TestContext Framework
          │
          ▼
Spring Test AOT Processing
          │
          ▼
Generated AOT Sources
          │
          ▼
Native Image Compilation
```

This is important because native images cannot always support the same dynamic behavior available to applications running on the JVM.

AOT processing helps Spring prepare the necessary infrastructure before native compilation.

---

## `process-test-aot` vs `process-aot`

Spring Boot provides separate Maven goals for application and test AOT processing.

### `process-aot`

```bash
mvn spring-boot:process-aot
```

Processes the main application and generates application-related AOT contributions.

This is commonly used when building a Spring Boot application as a native executable.

### `process-test-aot`

```bash
mvn spring-boot:process-test-aot
```

Processes test application contexts and generates test-related AOT contributions.

This is used when preparing Spring Boot tests for native execution.

The distinction is:

| Goal               | Purpose                             |
|--------------------|-------------------------------------|
| `process-aot`      | Processes the main application      |
| `process-test-aot` | Processes test application contexts |

This example focuses on `process-test-aot` because its objective is to demonstrate native test execution.

---

## Application Used in This Example

The application is intentionally small.

It contains:

- A Spring Boot application class.
- A service that provides a message.
- A REST controller that exposes the message.
- An integration test that verifies the HTTP endpoint.

The application exposes:

```http
GET /api/native/testing/message
```

Expected response:

```text
Hello! Welcome to Spring Native Testing.
```

### Service

The service provides the message:

```java
@Service
public class NativeTestingService {

    public String getMessage() {
        return "Hello! Welcome to Spring Native Testing.";
    }
}
```

### Controller

The controller exposes the service response through an HTTP endpoint:

```java
@RestController
@RequestMapping("/api/native/testing")
public class NativeTestingController {

    private final NativeTestingService nativeTestingService;

    public NativeTestingController(NativeTestingService nativeTestingService) {
        this.nativeTestingService = nativeTestingService;
    }

    @GetMapping("/message")
    public String getMessage() {
        return nativeTestingService.getMessage();
    }
}
```

The application itself does not contain special native-testing logic.

The same application and integration test are used for both JVM and native execution.

---

## Testing the Application

The example uses Spring Boot's `@SpringBootTest` annotation to start the complete application.

The test uses a random HTTP port:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
```

This starts the embedded web server on an available port.

The test then sends an actual HTTP request to the running application.

### Controller Integration Test

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
class NativeTestingControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnMessage() {
        String response = restTemplate.getForObject("http://localhost:" + port + "/api/native/testing/message",
                String.class);

        assertThat(response).isEqualTo("Hello! Welcome to Spring Native Testing.");
    }
}
```

The test verifies that:

1. The Spring application context starts successfully.
2. The embedded web server starts successfully.
3. The REST endpoint is accessible.
4. The controller delegates to the service.
5. The expected response is returned.

Because this is a full integration test, it exercises several application components together.

---

## Why Use `TestRestTemplate`?

`TestRestTemplate` is a Spring Boot testing utility for making HTTP requests against a running application.

It is particularly useful with:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
```

Unlike `MockMvc`, which performs requests through Spring MVC's mock servlet infrastructure, `TestRestTemplate` sends HTTP requests to the running embedded server.

This makes it suitable for demonstrating an end-to-end HTTP integration test.

The example uses the Spring Boot 4 REST test client support.

The relevant dependencies are:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-restclient</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-resttestclient</artifactId>
    <scope>test</scope>
</dependency>
```

The test also uses:

```java
@AutoConfigureTestRestTemplate
```

to enable the `TestRestTemplate` test infrastructure.

---

## Maven Configuration

This example uses a dedicated Maven profile named `native-test`.

The profile configures Spring Boot AOT processing and GraalVM Native Build Tools.

### Spring Boot Maven Plugin

The Spring Boot Maven Plugin executes the `process-test-aot` goal.

```xml
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <version>${spring-boot.version}</version>

    <executions>
        <execution>
            <id>process-test-aot</id>
            <goals>
                <goal>process-test-aot</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

This prepares the test application contexts for native execution.

### GraalVM Native Build Tools Plugin

The GraalVM Native Build Tools Maven Plugin provides the `test` goal.

```xml
<plugin>
    <groupId>org.graalvm.buildtools</groupId>
    <artifactId>native-maven-plugin</artifactId>
    <version>1.1.19</version>

    <extensions>true</extensions>

    <executions>
        <execution>
            <id>native-test</id>
            <goals>
                <goal>test</goal>
            </goals>
            <phase>test</phase>
        </execution>
    </executions>
</plugin>
```

The `test` goal builds and executes the native test executable.

The plugin version matches the version used in the other examples in this module.

### Native Testing Profile

The two plugin configurations are grouped under the `native-test` profile.

```xml
<profiles>
    <profile>
        <id>native-test</id>

        <build>
            <plugins>
                <!-- Spring Boot test AOT processing -->

                <!-- GraalVM native test execution -->
            </plugins>
        </build>
    </profile>
</profiles>
```

The profile is optional.

This allows ordinary JVM testing to remain the default workflow while native testing can be explicitly enabled when required.

---

## Why Use a Maven Profile?

Native image compilation is more resource-intensive than ordinary JVM test execution.

It can also take considerably longer.

Keeping native testing inside a dedicated Maven profile provides two separate workflows:

**Regular development:**

```bash
mvn test
```

**Native testing:**

```bash
mvn -Pnative-test test
```

This separation allows developers to run fast JVM tests frequently while running native tests when they specifically want to verify native compatibility.

---

## Running the Example

From the repository root, run the application:

```bash
mvn -pl 11-graalvm-native/native-testing spring-boot:run
```

The application starts on port `8097`.

Access the endpoint:

```bash
curl http://localhost:8097/api/native/testing/message
```

Expected response:

```text
Hello! Welcome to Spring Native Testing.
```

---

## Running the JVM Tests

Run the tests from the module directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 11-graalvm-native/native-testing clean test
```

These commands execute the tests on the JVM.

---

## Running the Native Tests

Native testing requires a compatible GraalVM JDK and a working Native Image installation.

Verify the environment:

```bash
java -version
native-image --version
```

Then execute the native test profile:

```bash
mvn -pl 11-graalvm-native/native-testing -Pnative-test test
```

This activates the native testing workflow.

The process includes:

1. Compiling the application and test classes.
2. Processing test application contexts using Spring AOT.
3. Generating the required AOT contributions.
4. Compiling the test suite into a native executable.
5. Executing the native test suite.

Native compilation can take considerably longer than JVM test execution.

---

## JVM Testing vs Native Testing Workflow

The example supports two distinct testing workflows.

### JVM Workflow

```text
mvn test
   │
   ▼
Compile Application
   │
   ▼
Compile Tests
   │
   ▼
Execute Tests on JVM
   │
   ▼
Test Results
```

### Native Workflow

```text
mvn -Pnative-test test
   │
   ▼
Compile Application
   │
   ▼
Compile Tests
   │
   ▼
Spring Test AOT Processing
   │
   ▼
Native Image Compilation
   │
   ▼
Execute Native Test Suite
   │
   ▼
Test Results
```

Both workflows execute the same integration test.

The difference is the runtime environment in which the test executes.

---

## Important Native Testing Considerations

Native testing is not simply another way of running ordinary JVM tests.

Native Image imposes restrictions on certain dynamic Java features.

Some examples include:

- Reflection that is not registered for native use.
- Dynamic class loading.
- Resources that are not included in the native image.
- Runtime-generated proxies.
- Framework integrations that depend on dynamic runtime behavior.

Spring AOT and runtime hints help address these limitations.

However, successful JVM tests do not automatically guarantee successful native tests.

Running the test suite as a native executable helps identify issues that ordinary JVM testing may not reveal.

---

## Native Testing vs Native Application Testing

It is important to distinguish between testing an application that runs as a native executable and running the tests themselves as native executables.

### Testing a Native Application

A native application is compiled into an executable, started, and tested externally.

```text
Application Source
       │
       ▼
Native Image Compilation
       │
       ▼
Native Application
       │
       ▼
External Tests
```

### Native Testing

The test suite itself is compiled into a native executable and executed in the native runtime environment.

```text
Application + Test Sources
          │
          ▼
Spring Test AOT Processing
          │
          ▼
Native Test Compilation
          │
          ▼
Native Test Executable
          │
          ▼
Test Execution
```

This example focuses on the second approach.

---

## Key Takeaways

- Native testing executes tests as GraalVM Native Image executables.
- JVM testing and native testing use different execution environments.
- Spring Boot provides `process-test-aot` for preparing test contexts ahead of time.
- Spring AOT generates contributions needed for native execution.
- GraalVM Native Build Tools provides the Maven `test` goal for native test execution.
- Native testing can reveal issues that ordinary JVM testing does not expose.
- A successful JVM test does not guarantee native compatibility.
- Maven profiles allow native testing to remain an optional development workflow.
- The same integration test can be executed in both JVM and native environments.
- Native testing complements ordinary JVM testing rather than replacing it.

---

## Next Example

The next example will explore **Containerized Native Applications**, including building a Spring Boot application as a GraalVM Native Image and packaging the resulting executable into a container image.
