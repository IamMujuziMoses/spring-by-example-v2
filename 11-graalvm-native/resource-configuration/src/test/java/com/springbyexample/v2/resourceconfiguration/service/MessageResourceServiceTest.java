package com.springbyexample.v2.resourceconfiguration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

/**
 * Tests for MessageResourceService.
 *
 * @author Mujuzi Moses
 */
public class MessageResourceServiceTest {

    private MessageResourceService messageResourceService;

    @BeforeEach
    void setUp() {
        messageResourceService = new MessageResourceService(new DefaultResourceLoader());
    }

    @Test
    void shouldLoadGreetingMessage() {
        assertThat(messageResourceService.getMessage("Greeting"))
                .isEqualTo("Hello! Welcome to GraalVM Resource Configuration.");
    }

    @Test
    void shouldLoadWelcomeMessage() {
        assertThat(messageResourceService.getMessage("Welcome"))
                .isEqualTo("Welcome! This example demonstrates classpath resource configuration.");
    }

    @Test
    void shouldRejectUnsupportedMessageType() {
        assertThatThrownBy(() -> messageResourceService.getMessage("Unknown"))
                .isInstanceOf(IllegalArgumentException.class).hasMessage("Unsupported message type: Unknown");
    }

    @Test
    void shouldThrowExceptionWhenResourceDoesNotExist() {
        String resourcePath = "classpath:messages/missing.txt";

        assertThatThrownBy(() -> messageResourceService.readResource(resourcePath))
                .isInstanceOf(IllegalStateException.class).hasMessage("Resource not found: " + resourcePath);
    }

    @Test
    void shouldTrimWhitespaceFromResourceContent() throws IOException {
        String resourcePath = "classpath:messages/test.txt";
        ResourceLoader resourceLoader = mock(ResourceLoader.class);
        Resource resource = mock(Resource.class);

        given(resourceLoader.getResource(resourcePath)).willReturn(resource);
        given(resource.exists()).willReturn(true);
        given(resource.getInputStream()).willReturn(
                new ByteArrayInputStream("  Hello Resource  \n".getBytes(StandardCharsets.UTF_8)));

        MessageResourceService service = new MessageResourceService(resourceLoader);

        assertThat(service.readResource(resourcePath)).isEqualTo("Hello Resource");
    }

    @Test
    void shouldWrapIOExceptionWhenReadingResource() throws IOException {
        String resourcePath = "classpath:messages/test.txt";
        IOException cause = new IOException("Unable to access resource");

        ResourceLoader resourceLoader = mock(ResourceLoader.class);
        Resource resource = mock(Resource.class);

        given(resourceLoader.getResource(resourcePath)).willReturn(resource);
        given(resource.exists()).willReturn(true);
        willThrow(cause).given(resource).getInputStream();

        MessageResourceService service = new MessageResourceService(resourceLoader);

        assertThatThrownBy(() -> service.readResource(resourcePath))
                .isInstanceOf(IllegalStateException.class).hasMessage("Unable to read resource: " + resourcePath)
                .hasCause(cause);
    }
}
