package com.springbyexample.v2.runtimehints.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.springbyexample.v2.runtimehints.service.RuntimeHintsService;

/**
 * Exposes endpoints demonstrating Spring Runtime Hints.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/native/runtime-hints")
public class RuntimeHintsController {

    private final RuntimeHintsService runtimeHintsService;

    public RuntimeHintsController(RuntimeHintsService runtimeHintsService) {
        this.runtimeHintsService = runtimeHintsService;
    }

    @GetMapping("/message")
    public String getMessage(@RequestParam(defaultValue = "reflection") String type) {
        return switch (type.toLowerCase()) {
            case "reflection" -> runtimeHintsService.getReflectiveMessage();
            case "resource" -> runtimeHintsService.getResourceMessage();
            case "serialization" -> runtimeHintsService.getSerializedMessage();
            case "proxy" -> runtimeHintsService.getProxyMessage();
            default -> throw new IllegalArgumentException("Unsupported runtime hint type: " + type);
        };
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArgumentException(IllegalArgumentException exception) {
        return exception.getMessage();
    }

}
