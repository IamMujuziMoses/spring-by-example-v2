package com.springbyexample.v2.resourceconfiguration.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

/**
 * Loads messages from classpath resources.
 *
 * @author Mujuzi Moses
 */
@Service
public class MessageResourceService {

    private static final String RESOURCE_LOCATION = "classpath:messages/";

    private final ResourceLoader resourceLoader;

    public MessageResourceService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String getMessage(String type) {
        if (!"Greeting".equals(type) && !"Welcome".equals(type)) {
            throw new IllegalArgumentException("Unsupported message type: " + type);
        }

        String resourcePath = RESOURCE_LOCATION + type.toLowerCase() + ".txt";

        return readResource(resourcePath);
    }

    String readResource(String resourcePath) {
        Resource resource = resourceLoader.getResource(resourcePath);

        if (!resource.exists()) {
            throw new IllegalStateException("Resource not found: " + resourcePath);
        }

        try (InputStream inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read resource: " + resourcePath, exception);
        }
    }
}
