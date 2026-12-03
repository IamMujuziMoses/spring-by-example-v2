package com.springbyexample.v2.containerizednativeapplication.service;

import org.springframework.stereotype.Service;

/**
 * Provides messages for the Containerized Native Application example.
 *
 * @author Mujuzi Moses
 */
@Service
public class NativeApplicationService {

    public String getMessage() {
        return "Hello! Welcome to the Containerized Native Application.";
    }
}
