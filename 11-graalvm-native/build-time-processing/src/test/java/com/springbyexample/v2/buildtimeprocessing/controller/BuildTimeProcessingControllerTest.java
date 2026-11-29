package com.springbyexample.v2.buildtimeprocessing.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.springbyexample.v2.buildtimeprocessing.service.BuildTimeProcessingService;

/**
 * Tests for BuildTimeProcessingController.
 *
 * @author Mujuzi Moses
 */
@WebMvcTest(BuildTimeProcessingController.class)
public class BuildTimeProcessingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BuildTimeProcessingService buildTimeProcessingService;

    @Test
    void shouldReturnBuildTimeProcessingMessage() throws Exception {
        when(buildTimeProcessingService.getMessage()).thenReturn("Hello! Welcome to Spring Build-Time Processing.");

        mockMvc.perform(get("/api/native/build-time-processing/message")).andExpect(status().isOk())
                .andExpect(content().string("Hello! Welcome to Spring Build-Time Processing."));
    }
}
