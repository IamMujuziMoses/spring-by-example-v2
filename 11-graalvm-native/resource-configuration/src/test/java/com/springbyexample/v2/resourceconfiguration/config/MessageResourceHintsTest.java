package com.springbyexample.v2.resourceconfiguration.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

/**
 * Tests for MessageResourceHints.
 *
 * @author Mujuzi Moses
 */
public class MessageResourceHintsTest {

    @Test
    void shouldRegisterMessageResources() {
        RuntimeHints hints = new RuntimeHints();

        new MessageResourceHints().registerHints(hints, getClass().getClassLoader());

        assertThat(RuntimeHintsPredicates.resource().forResource("messages/greeting.txt").test(hints))
                .isTrue();

        assertThat(RuntimeHintsPredicates.resource().forResource("messages/welcome.txt").test(hints))
                .isTrue();
    }
}
