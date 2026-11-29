package com.springbyexample.v2.runtimehints.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.predicate.RuntimeHintsPredicates;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;
import com.springbyexample.v2.runtimehints.service.MessageOperations;

/**
 * Tests for ApplicationRuntimeHints.
 *
 * @author Mujuzi Moses
 */
public class ApplicationRuntimeHintsTest {

    private RuntimeHints hints;

    @BeforeEach
    void setUp() {
        hints = new RuntimeHints();
        new ApplicationRuntimeHints().registerHints(hints, getClass().getClassLoader());
    }

    @Test
    void shouldRegisterReflectionHints() {
        assertThat(RuntimeHintsPredicates.reflection().onType(SerializableMessage.class)
                .withMemberCategory(MemberCategory.INVOKE_DECLARED_CONSTRUCTORS).test(hints)).isTrue();

        assertThat(RuntimeHintsPredicates.reflection().onType(SerializableMessage.class)
                .withMemberCategory(MemberCategory.INVOKE_PUBLIC_METHODS).test(hints)).isTrue();
    }

    @Test
    void shouldRegisterResourceHints() {
        assertThat(RuntimeHintsPredicates.resource().forResource("messages/runtime-hints.txt").test(hints))
                .isTrue();
    }

    @Test
    void shouldRegisterSerializationTypeReflectionHints() {
        assertThat(RuntimeHintsPredicates.reflection().onType(SerializableMessage.class).test(hints)).isTrue();
    }

    @Test
    void shouldRegisterJdkProxyHints() {
        assertThat(RuntimeHintsPredicates.proxies().forInterfaces(MessageOperations.class).test(hints)).isTrue();
    }

}
