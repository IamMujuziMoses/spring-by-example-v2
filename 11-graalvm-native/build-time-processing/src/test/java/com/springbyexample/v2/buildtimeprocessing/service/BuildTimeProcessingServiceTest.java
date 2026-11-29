package com.springbyexample.v2.buildtimeprocessing.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

/**
 * Tests for BuildTimeProcessingService.
 *
 * @author Mujuzi Moses
 */
public class BuildTimeProcessingServiceTest {

    private final BuildTimeProcessingService buildTimeProcessingService = new BuildTimeProcessingService();

    @Test
    void shouldCreateMessageReflectively() {
        String message = buildTimeProcessingService.getMessage();

        assertThat(message).isEqualTo("Hello! Welcome to Spring Build-Time Processing.");
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenMessageClassCannotBeFound() {
        assertThatThrownBy(() -> buildTimeProcessingService.createMessage("com.example.DoesNotExist"))
                .isInstanceOf(IllegalStateException.class).hasMessage("Unable to create the message reflectively.")
                .hasCauseInstanceOf(ClassNotFoundException.class);
    }

}
