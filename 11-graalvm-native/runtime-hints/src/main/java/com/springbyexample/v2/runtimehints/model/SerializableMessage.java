package com.springbyexample.v2.runtimehints.model;

import java.io.Serial;
import java.io.Serializable;

/**
 * Represents a message that supports Java serialization.
 *
 * @author Mujuzi Moses
 */
public record SerializableMessage(String content) implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

}
