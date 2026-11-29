package com.springbyexample.v2.runtimehints.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;

/**
 * Tests for MessageService.
 *
 * @author Mujuzi Moses
 */
public class MessageServiceTest {

    private final MessageService messageService = new MessageService();

    @Test
    void shouldCreateSerializableMessage() {
        SerializableMessage message = messageService.createSerializableMessage();

        assertThat(message).isNotNull();
        assertThat(message.content()).isEqualTo("This message supports Java serialization.");
    }

}
