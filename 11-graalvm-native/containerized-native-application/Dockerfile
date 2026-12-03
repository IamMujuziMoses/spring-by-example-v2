# Obtain Maven without using a JDK-specific Maven image for native compilation.
FROM maven:3.9.9-eclipse-temurin-21 AS maven

# Build the native executable using GraalVM for Java 21 on Oracle Linux 9.
FROM container-registry.oracle.com/graalvm/native-image:25 AS builder

COPY --from=maven /usr/share/maven /usr/share/maven

ENV MAVEN_HOME=/usr/share/maven
ENV PATH="${MAVEN_HOME}/bin:${PATH}"

WORKDIR /workspace

# Copy the root POM.
COPY pom.xml pom.xml

# Copy the root Checkstyle configuration.
COPY checkstyle.xml checkstyle.xml

# Copy the root Checkstyle configuration to the child module location.
COPY checkstyle.xml \
     11-graalvm-native/containerized-native-application/checkstyle.xml

# Copy the example's POM.
COPY 11-graalvm-native/containerized-native-application/pom.xml \
     11-graalvm-native/containerized-native-application/pom.xml

# Copy the example's source code.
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

# Run as a non-root user.
USER 10001

EXPOSE 8098

ENTRYPOINT ["./application"]
