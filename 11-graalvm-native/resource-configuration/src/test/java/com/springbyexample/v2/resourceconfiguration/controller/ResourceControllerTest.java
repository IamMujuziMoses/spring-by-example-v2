package com.springbyexample.v2.resourceconfiguration.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.springbyexample.v2.resourceconfiguration.service.MessageResourceService;

/**
 * Tests for ResourceController.
 *
 * @author Mujuzi Moses
 */
@WebMvcTest(ResourceController.class)
public class ResourceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MessageResourceService messageResourceService;

    @Test
    void shouldReturnGreetingMessage() throws Exception {
        given(messageResourceService.getMessage("Greeting"))
                .willReturn("Hello! Welcome to GraalVM Resource Configuration.");

        mockMvc.perform(get("/api/native/resources/message").param("type", "Greeting"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello! Welcome to GraalVM Resource Configuration."));
    }

    @Test
    void shouldReturnWelcomeMessage() throws Exception {
        given(messageResourceService.getMessage("Welcome"))
                .willReturn("Welcome! This example demonstrates classpath resource configuration.");

        mockMvc.perform(get("/api/native/resources/message").param("type", "Welcome"))
                .andExpect(status().isOk())
                .andExpect(content().string(
                        "Welcome! This example demonstrates classpath resource configuration."));
    }

    @Test
    void shouldUseGreetingAsDefaultMessageType() throws Exception {
        given(messageResourceService.getMessage("Greeting"))
                .willReturn("Hello! Welcome to GraalVM Resource Configuration.");

        mockMvc.perform(get("/api/native/resources/message")).andExpect(status().isOk())
                .andExpect(content().string("Hello! Welcome to GraalVM Resource Configuration."));
    }
}
