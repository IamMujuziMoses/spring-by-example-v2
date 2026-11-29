package com.springbyexample.v2.runtimehints.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;

/**
 * Demonstrates runtime operations that require GraalVM Native Image hints.
 *
 * @author Mujuzi Moses
 */
@Service
public class RuntimeHintsService {

    private static final String RESOURCE_PATH = "classpath:messages/runtime-hints.txt";

    private final ResourceLoader resourceLoader;

    public RuntimeHintsService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public String getReflectiveMessage() {
        return createReflectiveMessage(SerializableMessage.class.getName());
    }

    String createReflectiveMessage(String className) {
        try {
            Class<?> messageClass = Class.forName(className);

            SerializableMessage message = (SerializableMessage) messageClass.getDeclaredConstructor(String.class)
                    .newInstance("Hello! This message was created reflectively.");

            return message.content();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create message reflectively.", exception);
        }
    }

    public String getResourceMessage() {
        Resource resource = resourceLoader.getResource(RESOURCE_PATH);

        try (var inputStream = resource.getInputStream()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read resource: " + RESOURCE_PATH, exception);
        }
    }

    public String getSerializedMessage() {
        SerializableMessage original = new SerializableMessage("This message was serialized and deserialized.");

        try {
            byte[] serialized = serialize(original);
            SerializableMessage deserialized = deserialize(serialized);

            return deserialized.content();
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("Unable to serialize or deserialize message.", exception);
        }
    }

    public String getProxyMessage() {
        MessageOperations target = new MessageService();

        MessageOperations proxy = (MessageOperations) Proxy.newProxyInstance(MessageOperations.class.getClassLoader(),
                new Class<?>[]{MessageOperations.class},
                (proxyInstance, method, arguments) -> method.invoke(target, arguments));

        return proxy.getMessage();
    }

    byte[] serialize(SerializableMessage message) throws IOException {
        try (var outputStream = new ByteArrayOutputStream();
             var objectOutputStream = new ObjectOutputStream(outputStream)) {

            objectOutputStream.writeObject(message);
            return outputStream.toByteArray();
        }
    }

    SerializableMessage deserialize(byte[] serialized) throws IOException, ClassNotFoundException {

        try (var inputStream = new ByteArrayInputStream(serialized);
             var objectInputStream = new ObjectInputStream(inputStream)) {

            return (SerializableMessage) objectInputStream.readObject();
        }
    }

}
