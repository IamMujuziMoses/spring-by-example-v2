package com.springbyexample.v2.resourceconfiguration.config;

import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;

/**
 * Registers resource hints required by the application.
 *
 * @author Mujuzi Moses
 */
public class MessageResourceHints implements RuntimeHintsRegistrar {

    @Override
    public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
        hints.resources().registerPattern("messages/*.txt");
    }
}
