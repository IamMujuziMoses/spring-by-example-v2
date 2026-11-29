package com.springbyexample.v2.runtimehints.service;

import com.springbyexample.v2.runtimehints.model.SerializableMessage;

/**
 * Provides message implementations used by the Runtime Hints example.
 *
 * @author Mujuzi Moses
 */
public class MessageService implements MessageOperations {

    @Override
    public String getMessage() {
        return "Hello! Welcome to Spring Runtime Hints.";
    }

    public SerializableMessage createSerializableMessage() {
        return new SerializableMessage("This message supports Java serialization.");
    }

}
