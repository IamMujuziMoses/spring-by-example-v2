package com.springbyexample.v2.nativetesting.service;

import org.springframework.stereotype.Service;

/**
 * Provides messages for the Native Testing example.
 *
 * @author Mujuzi Moses
 */
@Service
public class NativeTestingService {

    public String getMessage() {
        return "Hello! Welcome to Spring Native Testing.";
    }
}
