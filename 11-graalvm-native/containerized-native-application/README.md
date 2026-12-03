# Containerized Native Application

This example demonstrates **containerizing a Spring Boot application compiled into a GraalVM Native Image using Docker**.

It focuses on how to build a native executable using GraalVM Native Image, package it into a Docker container using a multi-stage Dockerfile, and run it in a lightweight Oracle Linux runtime environment without requiring a JDK, Maven, or GraalVM in the final image.

## What This Example Demonstrates

- What a GraalVM Native Image is.
- The difference between JVM applications and native executables.
- Spring Boot Ahead-of-Time (AOT) processing.
- Compiling a Spring Boot application into a native executable.
- Using the GraalVM Native Maven Plugin.
- Building native executables inside Docker.
- Multi-stage Docker builds.
- Separating build-time and runtime dependencies.
- Using Oracle Linux as a runtime environment.
- Running a Spring Boot native executable inside a Docker container.
- Exposing application ports through Docker.
- Testing a containerized native application using HTTP requests.

---

## What Is a GraalVM Native Image?

A GraalVM Native Image is an executable generated ahead of time from an application and its dependencies.

Unlike a traditional JVM application, which requires a Java Virtual Machine to execute bytecode, a native executable contains machine code generated for a specific operating system and architecture.

A simplified comparison looks like this:

### Traditional JVM Application

```text
Java Source Code
       |
       v
Java Compiler
       |
       v
Java Bytecode
       |
       v
JVM Runtime
       |
       v
Running Application
```

### Native Application

```text
Java Source Code
       |
       v
Java Compiler
       |
       v
Java Bytecode
       |
       v
Spring AOT Processing
       |
       v
GraalVM Native Image
       |
       v
Native Executable
       |
       v
Running Application
```

Native executables can provide:

- Faster application startup.
- Reduced memory consumption in many workloads.
- Smaller runtime environments.
- Reduced dependency on a JVM at runtime.

However, native compilation has trade-offs:

- Native compilation can be resource-intensive.
- Build times are generally longer than ordinary JVM builds.
- Reflection, dynamic class loading, and resource access may require additional configuration.
- Native executables are platform-specific.
- Some JVM capabilities have limitations or different behavior in native environments.

---

## What Is Containerized Native Application Deployment?

Containerized native application deployment combines GraalVM Native Image compilation with Docker containerization.

Instead of packaging a Spring Boot executable JAR together with a Java runtime, the application is compiled into a native executable and packaged into a container.

The resulting container only needs the native executable and its required runtime libraries.

This example uses a multi-stage Docker build to separate the environment used to compile the application from the environment used to execute it.

Conceptually:

```text
             Docker Build
                  |
                  v
        +---------------------+
        |   Builder Stage     |
        |                     |
        | Maven               |
        | GraalVM Native Image|
        | Spring AOT          |
        +---------------------+
                  |
                  v
          Native Executable
                  |
                  v
        +---------------------+
        |   Runtime Stage     |
        |                     |
        | Oracle Linux 9 Slim |
        | Zlib Runtime        |
        | Native Executable   |
        +---------------------+
                  |
                  v
          Running Container
```

The builder stage contains the tools required to compile the application.

The runtime stage contains only what is necessary to execute the generated native executable.

---

## Spring Boot Application

The example uses a simple Spring Boot application with a service and REST controller.

The application exposes an HTTP endpoint that returns a welcome message.

### Main Application Class

```java
@SpringBootApplication
public class ContainerizedNativeApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContainerizedNativeApplication.class, args);
    }
}
```

The `@SpringBootApplication` annotation enables Spring Boot auto-configuration and component scanning.

The `main` method provides the application entry point.

### Service

```java
@Service
public class NativeApplicationService {

    public String getMessage() {
        return "Hello! Welcome to the Containerized Native Application.";
    }
}
```

The service provides the message returned by the REST endpoint.

It keeps the application logic separate from the web layer.

### REST Controller

```java
@RestController
@RequestMapping("/api/native/container")
public class NativeApplicationController {

    private final NativeApplicationService nativeApplicationService;

    public NativeApplicationController(NativeApplicationService nativeApplicationService) {
        this.nativeApplicationService = nativeApplicationService;
    }

    @GetMapping("/message")
    public String getMessage() {
        return nativeApplicationService.getMessage();
    }
}
```

The controller exposes the following endpoint:

```text
GET /api/native/container/message
```

It delegates the request to `NativeApplicationService` and returns the resulting message.

---

## Application Configuration

The application uses the following configuration:

```yaml
server:
  port: 8098

spring:
  application:
    name: containerized-native-application
```

The application listens on port `8098`.

Docker will expose this port so that the application can be accessed from the host machine.

---

## Building a Native Executable with Maven

The example uses the GraalVM Native Maven Plugin to compile the Spring Boot application into a native executable.

The native build is activated through the `native` Maven profile.

Conceptually, the build involves two important operations:

1. Spring Boot AOT processing.
2. GraalVM Native Image compilation.

### Spring Boot AOT Processing

Ahead-of-Time processing prepares the application for native compilation.

Spring Boot analyzes the application and generates code and metadata that allow parts of the application initialization process to be performed at build time.

This reduces the amount of dynamic processing required at runtime.

The Spring Boot Maven Plugin provides the `process-aot` goal:

```xml
<execution>
    <id>process-aot</id>
    <goals>
        <goal>process-aot</goal>
    </goals>
</execution>
```

### GraalVM Native Maven Plugin

The GraalVM Native Maven Plugin integrates Native Image compilation into the Maven build.

An example plugin configuration is:

```xml
<plugin>
    <groupId>org.graalvm.buildtools</groupId>
    <artifactId>native-maven-plugin</artifactId>
    <version>1.1.19</version>
    <extensions>true</extensions>
    <configuration>
        <imageName>containerized-native-application</imageName>
    </configuration>
    <executions>
        <execution>
            <id>build-native</id>
            <goals>
                <goal>compile-no-fork</goal>
            </goals>
            <phase>package</phase>
        </execution>
    </executions>
</plugin>
```

The `imageName` configuration specifies the name of the generated native executable.

The `compile-no-fork` goal performs native compilation as part of the Maven lifecycle.

The plugin is configured inside the `native` Maven profile so that native compilation is only activated when explicitly requested.

### Native Build Command

The native profile can be activated using:

```bash
mvn -Pnative -DskipTests clean package
```

This command:

- Activates the native Maven profile.
- Skips test execution.
- Cleans the previous build output.
- Compiles the application.
- Performs Spring AOT processing.
- Generates the native executable.

The generated executable is placed in the module's `target` directory.

For this example:

```text
target/containerized-native-application
```

The native executable is generated for the operating system and architecture of the environment performing the compilation.

This is why the example performs native compilation inside Docker rather than generating the executable directly on the host machine.

---

## Multi-Stage Docker Builds

The example uses a multi-stage Dockerfile.

Multi-stage builds allow different environments to be used for building and running an application.

The builder stage contains the development and compilation tools, while the runtime stage contains only the application and its runtime dependencies.

This avoids including unnecessary build tools in the final image.

### Builder Stage

The builder stage uses Maven and Oracle GraalVM Native Image.

```dockerfile
FROM maven:3.9.9-eclipse-temurin-21 AS maven

FROM container-registry.oracle.com/graalvm/native-image:25 AS builder
```

The Maven image provides the Maven installation.

The GraalVM image provides:

- A Java runtime and development environment.
- GraalVM Native Image.
- The tools required for native compilation.

Maven is copied into the GraalVM builder image:

```dockerfile
COPY --from=maven /usr/share/maven /usr/share/maven

ENV MAVEN_HOME=/usr/share/maven
ENV PATH="${MAVEN_HOME}/bin:${PATH}"
```

The builder stage then establishes its working directory:

```dockerfile
WORKDIR /workspace
```

### Copying the Project Files

The root Maven POM is copied because the example inherits from the repository's root POM.

```dockerfile
COPY pom.xml pom.xml
```

The root Checkstyle configuration is also copied.

```dockerfile
COPY checkstyle.xml checkstyle.xml

COPY checkstyle.xml \
     11-graalvm-native/containerized-native-application/checkstyle.xml
```

The second copy makes the Checkstyle configuration available at the location expected by the Maven build when it runs from the child module.

The example's POM and source files are then copied:

```dockerfile
COPY 11-graalvm-native/containerized-native-application/pom.xml \
     11-graalvm-native/containerized-native-application/pom.xml

COPY 11-graalvm-native/containerized-native-application/src \
     11-graalvm-native/containerized-native-application/src
```

Only the files required to build this example are included.

### Building the Native Executable

The native build is executed inside the builder stage:

```dockerfile
RUN mvn -f 11-graalvm-native/containerized-native-application/pom.xml \
    -Pnative \
    -DskipTests \
    clean package
```

This invokes Maven against the example's POM.

The `-Pnative` option activates native compilation.

The `-DskipTests` option skips test execution during the Docker image build.

The native executable is generated under:

```text
/workspace/11-graalvm-native/containerized-native-application/target/
```

The resulting executable is then available for copying into the runtime stage.

---

## Runtime Stage

The runtime stage uses Oracle Linux 9 Slim:

```dockerfile
FROM oraclelinux:9-slim AS runtime
```

Unlike the builder stage, this image does not contain Maven or GraalVM.

It provides a lightweight Linux environment for executing the native application.

### Installing Runtime Dependencies

The example installs `zlib`:

```dockerfile
RUN microdnf install -y zlib \
    && microdnf clean all
```

The native executable requires the appropriate runtime libraries available in the target environment.

Installing `zlib` provides the required compression library.

The package manager cache is cleaned afterward to avoid retaining unnecessary package metadata in the image.

### Setting the Working Directory

```dockerfile
WORKDIR /app
```

The application executable will be placed in `/app`.

### Copying the Native Executable

The executable is copied from the builder stage:

```dockerfile
COPY --from=builder \
    --chown=10001:0 \
    /workspace/11-graalvm-native/containerized-native-application/target/containerized-native-application \
    ./application
```

The `--from=builder` option copies the executable from the builder stage rather than the host machine.

The `--chown=10001:0` option assigns ownership to user ID `10001` and group ID `0`.

This prepares the executable for running under a non-root user.

### Running as a Non-Root User

```dockerfile
USER 10001
```

The application runs as a non-root user.

Running containers without root privileges reduces the impact of potential application vulnerabilities and follows a common container security practice.

### Exposing the Application Port

```dockerfile
EXPOSE 8098
```

This documents the port used by the application.

Docker port publishing is still required to make the container port accessible from the host.

### Starting the Application

```dockerfile
ENTRYPOINT ["./application"]
```

The container executes the native executable when it starts.

There is no need to invoke `java -jar` because the application is already compiled into a native executable.

---

## Complete Dockerfile

The complete multi-stage Dockerfile is:

```dockerfile
# Obtain Maven without using a JDK-specific Maven image for native compilation.
FROM maven:3.9.9-eclipse-temurin-21 AS maven

# Build the application using GraalVM Native Image 25.
FROM container-registry.oracle.com/graalvm/native-image:25 AS builder

COPY --from=maven /usr/share/maven /usr/share/maven

ENV MAVEN_HOME=/usr/share/maven
ENV PATH="${MAVEN_HOME}/bin:${PATH}"

WORKDIR /workspace

# Copy the root POM because the example inherits from it.
COPY pom.xml pom.xml

# Copy the root Checkstyle configuration.
COPY checkstyle.xml checkstyle.xml

# Copy the root Checkstyle configuration to the child module location.
COPY checkstyle.xml \
     11-graalvm-native/containerized-native-application/checkstyle.xml

# Copy the example's POM and source code.
COPY 11-graalvm-native/containerized-native-application/pom.xml \
     11-graalvm-native/containerized-native-application/pom.xml

COPY 11-graalvm-native/containerized-native-application/src \
     11-graalvm-native/containerized-native-application/src

# Run Spring AOT processing and compile the native executable.
RUN mvn -f 11-graalvm-native/containerized-native-application/pom.xml \
    -Pnative \
    -DskipTests \
    clean package

# Use a smaller runtime image without Maven or GraalVM.
FROM oraclelinux:9-slim AS runtime

# Install the zlib runtime dependency used by native executables.
RUN microdnf install -y zlib \
    && microdnf clean all

WORKDIR /app

# Copy the native executable from the builder stage.
COPY --from=builder \
    --chown=10001:0 \
    /workspace/11-graalvm-native/containerized-native-application/target/containerized-native-application \
    ./application

# Run the application as a non-root user.
USER 10001

EXPOSE 8098

ENTRYPOINT ["./application"]
```

---

## Docker Ignore Configuration

The example uses a Dockerfile-specific ignore file to prevent unnecessary files from being included in the build context.

File:

```text
Dockerfile.dockerignore
```

Configuration:

```dockerignore
.git
.gitignore
.idea
.vscode
.DS_Store
*.iml

**/target
```

This excludes IDE files, Git metadata, and Maven build output from the Docker build context.

The Docker build still uses the repository root as its context because the example depends on the root Maven POM and Checkstyle configuration.

---

## Java Version and GraalVM Version

This example uses Java 21 as its application compilation target and Oracle GraalVM Native Image 25 as its native compilation environment.

These are separate concerns.

The Maven compiler release remains:

```xml
<maven.compiler.release>21</maven.compiler.release>
```

GraalVM 25 provides the native compilation environment, while the application is compiled to Java 21-compatible bytecode.

The final container does not need a Java runtime because the application runs as a native executable.

The native executable is nevertheless platform-specific. The builder and runtime environments must be compatible in terms of operating system, architecture, and required system libraries.

---

## Building the Docker Image

Run the following command from the repository root:

```bash
docker build \
  -f 11-graalvm-native/containerized-native-application/Dockerfile \
  -t spring-by-example/containerized-native-application:latest \
  .
```

The command:

- Uses the repository root as the Docker build context.
- Specifies the example's Dockerfile.
- Builds the native executable inside the builder stage.
- Creates the final runtime image.
- Tags the resulting image.

The final image is named:

```text
spring-by-example/containerized-native-application:latest
```

Native compilation can take considerably longer than an ordinary Maven build because GraalVM performs extensive analysis and ahead-of-time compilation.

The first build may also take longer because Docker needs to download the required base images and Maven dependencies.

---

## Running the Docker Container

After the image has been built, start a container:

```bash
docker run -d \
  --name containerized-native-application \
  -p 8098:8098 \
  spring-by-example/containerized-native-application:latest
```

The options mean:

| Option         | Description                                     |
|----------------|-------------------------------------------------|
| `-d`           | Runs the container in detached mode.            |
| `--name`       | Assigns a name to the container.                |
| `-p 8098:8098` | Maps host port `8098` to container port `8098`. |
| Image name     | Specifies the Docker image to run.              |

The application is now accessible at:

```text
http://localhost:8098
```

---

## Verifying the Container

Use `docker ps` to verify that the container is running:

```bash
docker ps
```

The container should appear with a status similar to:

```text
CONTAINER ID   IMAGE                                                       STATUS
eba3d3617997   spring-by-example/containerized-native-application:latest   Up
```

### Inspecting Application Logs

Use the following command to inspect the application startup logs:

```bash
docker logs containerized-native-application
```

The application should report that Tomcat started on port `8098`.

For example:

```text
Tomcat started on port 8098 (http) with context path '/'
Started ContainerizedNativeApplication in 0.446 seconds
```

The startup time depends on the environment and should not be treated as a guaranteed performance measurement.

---

## Testing the REST Endpoint

The application exposes:

```text
GET /api/native/container/message
```

Use `curl` to send an HTTP request:

```bash
curl -i http://localhost:8098/api/native/container/message
```

Expected response:

```text
HTTP/1.1 200
Content-Type: text/plain;charset=UTF-8

Hello! Welcome to the Containerized Native Application.
```

This verifies that:

- The container is running.
- The native executable started successfully.
- The embedded Tomcat server is available.
- Docker port mapping works.
- The REST endpoint responds successfully.
- The application returns the expected message.

---

## Integration Testing

The example includes an integration test that starts the Spring Boot application on a random port and sends an HTTP request to the running server.

The test uses Java's built-in `HttpClient`.

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NativeApplicationControllerTest {

    @LocalServerPort
    private int port;

    @Test
    void shouldReturnMessage() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + "/api/native/container/message")).GET().build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).isEqualTo("Hello! Welcome to the Containerized Native Application.");
    }
}
```

### Why Use a Random Port?

The test uses:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
```

This starts the application with an embedded web server on an available random port.

It avoids conflicts with other applications that might already be using the configured application port.

### Why Use `HttpClient`?

Java's built-in `HttpClient` allows the test to send a real HTTP request to the embedded server without introducing an additional HTTP testing client dependency.

The test verifies both:

- The HTTP response status.
- The response body.

This is an integration test of the JVM application. It does not independently execute the generated native binary.

The container verification commands demonstrate that the native executable itself can start and serve HTTP requests.

---

## Running the Tests

Run the tests from the example directory:

```bash
mvn test
```

Or from the repository root:

```bash
mvn -pl 11-graalvm-native/containerized-native-application test
```

The tests run against the regular JVM application.

The Docker build uses `-DskipTests` because the example's tests are executed separately before building the native container image.

---

## Inspecting the Docker Image

After building the image, inspect it using:

```bash
docker image ls spring-by-example/containerized-native-application
```

The example produced an image with the following size:

```text
REPOSITORY                                           TAG       SIZE
spring-by-example/containerized-native-application   latest    193MB
```

The final image contains the native executable and its required runtime dependencies.

It does not contain:

- Maven.
- The GraalVM development environment.
- The application source code.
- The Maven build output.
- A separate JVM runtime.

The final image size depends on the selected base image, installed runtime libraries, native executable, and build configuration.

---

## Cleaning Up

After testing the application, stop and remove the container:

```bash
docker stop containerized-native-application
docker rm containerized-native-application
```

The Docker image remains available locally.

To remove the image as well:

```bash
docker rmi spring-by-example/containerized-native-application:latest
```

---

## Native Image Compilation vs Container Runtime

It is important to distinguish native compilation from container execution.

### Native Compilation

Native compilation happens during the Docker build.

```text
Java Application
       |
       v
Spring AOT
       |
       v
GraalVM Native Image
       |
       v
Native Executable
```

This process requires the GraalVM Native Image toolchain.

### Container Runtime

The final container only executes the generated executable.

```text
Docker Container
       |
       v
Oracle Linux Runtime
       |
       v
Native Executable
       |
       v
Spring Boot Application
```

GraalVM and Maven are not required in the final runtime container.

This separation is one of the main benefits of the multi-stage build.

---

## JVM Container vs Native Container

A conventional Spring Boot container generally packages an executable JAR and requires a Java runtime.

A native container packages a native executable instead.

| Aspect                 | JVM Container                     | Native Container                             |
|------------------------|-----------------------------------|----------------------------------------------|
| Application artifact   | Executable JAR                    | Native executable                            |
| Runtime requirement    | JVM                               | Compatible native runtime environment        |
| Startup                | JVM initialization required       | Generally faster startup                     |
| Build process          | Java compilation and packaging    | AOT processing and native compilation        |
| Build complexity       | Lower                             | Higher                                       |
| Compilation time       | Generally shorter                 | Generally longer                             |
| Runtime memory         | Depends on JVM and application    | Often lower, workload-dependent              |
| Platform compatibility | JVM available for target platform | Native executable must match target platform |

Neither approach is universally preferable.

The appropriate choice depends on application requirements, deployment environments, startup characteristics, memory constraints, and operational considerations.

---

## Important Considerations

### 1. Platform Compatibility

Native executables are generated for a particular operating system and CPU architecture.

An executable built for Linux AMD64 cannot automatically be assumed to work on Linux ARM64 or macOS.

The builder and runtime environments must also have compatible system libraries.

This example builds and runs the executable inside compatible Linux-based Docker stages.

### 2. Native Image Build Resources

Native compilation can require substantial memory and CPU resources.

Unlike ordinary JVM compilation, GraalVM performs whole-application analysis and native code generation.

The build duration and memory requirements depend on:

- Application size.
- Number of dependencies.
- Reachability analysis.
- GraalVM version.
- Available CPU resources.
- Available memory.

A small application can still take considerably longer to compile into a native executable than to package as a regular JAR.

### 3. Reflection and Dynamic Features

Native Image performs static analysis to determine which application components are reachable.

Features such as reflection, dynamic class loading, serialization, and resource access may require additional runtime hints or configuration.

Spring Boot AOT processing and Spring's runtime hints infrastructure help prepare applications for native compilation.

### 4. Runtime Dependencies

A native executable does not necessarily contain every system library it needs.

The final container must provide the required runtime dependencies.

This example installs `zlib` in the Oracle Linux runtime stage.

### 5. Non-Root Execution

The example runs the application using a non-root user:

```dockerfile
USER 10001
```

This follows the principle of least privilege and avoids running the application as the container's root user.

---

## Key Takeaways

- GraalVM Native Image compiles Java applications into native executables ahead of time.
- Spring Boot AOT processing prepares applications for native compilation.
- The GraalVM Native Maven Plugin integrates native compilation into Maven.
- Native compilation can be performed inside Docker.
- Multi-stage Docker builds separate compilation tools from runtime dependencies.
- The builder stage contains Maven and GraalVM.
- The runtime stage contains the native executable and required runtime libraries.
- The final container does not need Maven, GraalVM, or a separate JVM.
- Native executables are platform-specific.
- Native compilation can require considerably more build resources than ordinary JVM compilation.
- Docker port publishing makes the application accessible from the host.
- Containerized native applications can provide fast startup and reduced runtime dependencies.

---

## Next Example

This completes the **GraalVM Native** examples in Module 11.
