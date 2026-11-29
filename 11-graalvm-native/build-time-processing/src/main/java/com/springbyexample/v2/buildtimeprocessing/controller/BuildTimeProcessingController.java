package com.springbyexample.v2.buildtimeprocessing.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.springbyexample.v2.buildtimeprocessing.service.BuildTimeProcessingService;

/**
 * Exposes the build-time processing demonstration.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/native/build-time-processing")
public class BuildTimeProcessingController {

    private final BuildTimeProcessingService buildTimeProcessingService;

    public BuildTimeProcessingController(BuildTimeProcessingService buildTimeProcessingService) {
        this.buildTimeProcessingService = buildTimeProcessingService;
    }

    @GetMapping("/message")
    public String getMessage() {
        return buildTimeProcessingService.getMessage();
    }
}
