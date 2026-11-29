package com.springbyexample.v2.resourceconfiguration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportRuntimeHints;

import com.springbyexample.v2.resourceconfiguration.config.MessageResourceHints;

/**
 * Main application class for the resource configuration example.
 *
 * @author Mujuzi Moses
 */
@SpringBootApplication
@ImportRuntimeHints(MessageResourceHints.class)
public class ResourceConfigurationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResourceConfigurationApplication.class, args);
    }
}
