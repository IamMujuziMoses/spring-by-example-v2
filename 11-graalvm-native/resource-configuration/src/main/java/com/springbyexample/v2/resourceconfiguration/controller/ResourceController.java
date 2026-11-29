package com.springbyexample.v2.resourceconfiguration.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.springbyexample.v2.resourceconfiguration.service.MessageResourceService;

/**
 * Exposes classpath resource configuration functionality.
 *
 * @author Mujuzi Moses
 */
@RestController
@RequestMapping("/api/native/resources")
public class ResourceController {

    private final MessageResourceService messageResourceService;

    public ResourceController(MessageResourceService messageResourceService) {
        this.messageResourceService = messageResourceService;
    }

    @GetMapping("/message")
    public String getMessage(@RequestParam(defaultValue = "Greeting") String type) {
        return messageResourceService.getMessage(type);
    }
}
