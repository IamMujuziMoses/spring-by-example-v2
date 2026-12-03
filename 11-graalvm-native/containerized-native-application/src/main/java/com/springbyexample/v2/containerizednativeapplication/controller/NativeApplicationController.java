package com.springbyexample.v2.containerizednativeapplication.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springbyexample.v2.containerizednativeapplication.service.NativeApplicationService;

/**
 * Exposes endpoints for the Containerized Native Application example.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/native/container")
public class NativeApplicationController {

    private final NativeApplicationService nativeApplicationService;

    public NativeApplicationController(NativeApplicationService nativeApplicationService) {
        this.nativeApplicationService = nativeApplicationService;
    }

    @GetMapping("/message")
    public String getMessage() {
        return nativeApplicationService.getMessage();
    }
}
