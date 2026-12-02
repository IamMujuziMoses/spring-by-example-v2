package com.springbyexample.v2.nativetesting.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springbyexample.v2.nativetesting.service.NativeTestingService;

/**
 * Exposes endpoints for the Native Testing example.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/native/testing")
public class NativeTestingController {

    private final NativeTestingService nativeTestingService;

    public NativeTestingController(NativeTestingService nativeTestingService) {
        this.nativeTestingService = nativeTestingService;
    }

    @GetMapping("/message")
    public String getMessage() {
        return nativeTestingService.getMessage();
    }
}
