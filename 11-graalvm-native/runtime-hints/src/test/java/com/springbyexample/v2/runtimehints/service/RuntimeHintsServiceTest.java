package com.springbyexample.v2.runtimehints.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import java.io.IOException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;

/**
 * Tests for RuntimeHintsService.
 *
 * @author Mujuzi Moses
 */
public class RuntimeHintsServiceTest {

    private RuntimeHintsService runtimeHintsService;

    @BeforeEach
    void setUp() {
        ResourceLoader resourceLoader = new DefaultResourceLoader();
        runtimeHintsService = new RuntimeHintsService(resourceLoader);
    }

    @Test
    void shouldCreateMessageUsingReflection() {
        assertThat(runtimeHintsService.getReflectiveMessage())
                .isEqualTo("Hello! This message was created reflectively.");
    }

    @Test
    void shouldThrowExceptionWhenReflectiveClassCannotBeFound() {
        assertThatThrownBy(() -> runtimeHintsService.createReflectiveMessage("com.example.DoesNotExist"))
                .isInstanceOf(IllegalStateException.class).hasMessage("Unable to create message reflectively.")
                .hasCauseInstanceOf(ClassNotFoundException.class);
    }

    @Test
    void shouldLoadMessageResource() {
        assertThat(runtimeHintsService.getResourceMessage()).contains("Spring Runtime Hints provide metadata");
    }

    @Test
    void shouldWrapIOExceptionWhenReadingResource() throws IOException {
        ResourceLoader resourceLoader = mock(ResourceLoader.class);
        Resource resource = mock(Resource.class);
        IOException cause = new IOException("Unable to access resource");

        given(resourceLoader.getResource("classpath:messages/runtime-hints.txt")).willReturn(resource);
        given(resource.getInputStream()).willThrow(cause);

        RuntimeHintsService service = new RuntimeHintsService(resourceLoader);

        assertThatThrownBy(service::getResourceMessage).isInstanceOf(IllegalStateException.class)
                .hasMessage("Unable to read resource: classpath:messages/runtime-hints.txt").hasCause(cause);
    }

    @Test
    void shouldSerializeAndDeserializeMessage() {
        assertThat(runtimeHintsService.getSerializedMessage())
                .isEqualTo("This message was serialized and deserialized.");
    }

    @Test
    void shouldWrapIOExceptionWhenSerializingMessage() throws IOException {
        RuntimeHintsService service = spy(runtimeHintsService);
        IOException cause = new IOException("Serialization failed");

        doThrow(cause).when(service).serialize(any(SerializableMessage.class));

        assertThatThrownBy(service::getSerializedMessage).isInstanceOf(IllegalStateException.class)
                .hasMessage("Unable to serialize or deserialize message.").hasCause(cause);
    }

    @Test
    void shouldWrapClassNotFoundExceptionWhenDeserializingMessage() throws IOException, ClassNotFoundException {
        RuntimeHintsService service = spy(runtimeHintsService);
        ClassNotFoundException cause = new ClassNotFoundException("Message class not found");

        doThrow(cause).when(service).deserialize(any(byte[].class));

        assertThatThrownBy(service::getSerializedMessage).isInstanceOf(IllegalStateException.class)
                .hasMessage("Unable to serialize or deserialize message.").hasCause(cause);
    }

    @Test
    void shouldInvokeMessageThroughJdkProxy() {
        assertThat(runtimeHintsService.getProxyMessage()).isEqualTo("Hello! Welcome to Spring Runtime Hints.");
    }

}
