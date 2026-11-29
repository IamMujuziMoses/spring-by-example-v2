package com.springbyexample.v2.runtimehints.config;

import org.jspecify.annotations.NonNull;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;
import com.springbyexample.v2.runtimehints.service.MessageOperations;

/**
 * Registers runtime hints required by the application for GraalVM Native Image.
 *
 * @author Mujuzi Moses
 */
public class ApplicationRuntimeHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(@NonNull RuntimeHints hints, ClassLoader classLoader) {
        registerReflectionHints(hints);
        registerResourceHints(hints);
        registerSerializationHints(hints);
        registerProxyHints(hints);
    }

    private void registerReflectionHints(RuntimeHints hints) {
        hints.reflection().registerType(SerializableMessage.class, MemberCategory.INVOKE_DECLARED_CONSTRUCTORS,
                MemberCategory.INVOKE_PUBLIC_METHODS);
    }

    private void registerResourceHints(RuntimeHints hints) {
        hints.resources().registerPattern("messages/*.txt");
    }

    private void registerSerializationHints(RuntimeHints hints) {
        hints.reflection().registerType(SerializableMessage.class);
    }

    private void registerProxyHints(RuntimeHints hints) {
        hints.proxies().registerJdkProxy(MessageOperations.class);
    }

}
