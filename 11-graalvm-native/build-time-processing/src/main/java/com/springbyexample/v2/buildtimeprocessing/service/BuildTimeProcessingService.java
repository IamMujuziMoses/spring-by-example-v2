package com.springbyexample.v2.buildtimeprocessing.service;

import org.springframework.stereotype.Service;

import com.springbyexample.v2.buildtimeprocessing.model.BuildTimeMessage;

/**
 * Provides message creation using reflection.
 *
 * @author Mujuzi Moses
 */
@Service
public class BuildTimeProcessingService {

    public String getMessage() {
        return createMessage(BuildTimeMessage.class.getName());
    }

    String createMessage(String className) {
        try {
            Class<?> messageClass = Class.forName(className);

            BuildTimeMessage message = (BuildTimeMessage) messageClass.getDeclaredConstructor(String.class)
                    .newInstance("Hello! Welcome to Spring Build-Time Processing.");

            return message.content();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to create the message reflectively.", exception);
        }
    }
}
