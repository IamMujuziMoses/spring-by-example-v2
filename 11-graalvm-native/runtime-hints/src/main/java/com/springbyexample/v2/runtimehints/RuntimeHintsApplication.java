package com.springbyexample.v2.runtimehints;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportRuntimeHints;

import com.springbyexample.v2.runtimehints.config.ApplicationRuntimeHints;

/**
 * Main application class for the Runtime Hints example.
 *
 * @author Mujuzi Moses
 */
@SpringBootApplication
@ImportRuntimeHints(ApplicationRuntimeHints.class)
public class RuntimeHintsApplication {

    public static void main(String[] args) {
        SpringApplication.run(RuntimeHintsApplication.class, args);
    }

}