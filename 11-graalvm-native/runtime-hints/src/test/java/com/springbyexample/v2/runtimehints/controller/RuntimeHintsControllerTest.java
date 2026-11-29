package com.springbyexample.v2.runtimehints.controller;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.springbyexample.v2.runtimehints.service.RuntimeHintsService;

/**
 * Tests for RuntimeHintsController.
 *
 * @author Mujuzi Moses
 */
@WebMvcTest(RuntimeHintsController.class)
public class RuntimeHintsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RuntimeHintsService runtimeHintsService;

    @Test
    void shouldReturnReflectiveMessage() throws Exception {
        given(runtimeHintsService.getReflectiveMessage()).willReturn("Hello! This message was created reflectively.");

        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "reflection"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello! This message was created reflectively."));
    }

    @Test
    void shouldReturnResourceMessage() throws Exception {
        given(runtimeHintsService.getResourceMessage()).willReturn("Resource message");

        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "resource"))
                .andExpect(status().isOk()).andExpect(content().string("Resource message"));
    }

    @Test
    void shouldReturnSerializedMessage() throws Exception {
        given(runtimeHintsService.getSerializedMessage()).willReturn("Serialized message");

        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "serialization"))
                .andExpect(status().isOk()).andExpect(content().string("Serialized message"));
    }

    @Test
    void shouldReturnProxyMessage() throws Exception {
        given(runtimeHintsService.getProxyMessage()).willReturn("Proxy message");

        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "proxy"))
                .andExpect(status().isOk()).andExpect(content().string("Proxy message"));
    }

    @Test
    void shouldUseReflectionAsDefaultMessageType() throws Exception {
        given(runtimeHintsService.getReflectiveMessage()).willReturn("Default message");

        mockMvc.perform(get("/api/native/runtime-hints/message"))
                .andExpect(status().isOk()).andExpect(content().string("Default message"));
    }

    @Test
    void shouldRejectUnsupportedMessageType() throws Exception {
        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Unsupported runtime hint type: unknown"));
    }

    @Test
    void shouldAcceptMessageTypeInUpperCase() throws Exception {
        given(runtimeHintsService.getReflectiveMessage()).willReturn("Reflection message");

        mockMvc.perform(get("/api/native/runtime-hints/message").param("type", "REFLECTION"))
                .andExpect(status().isOk()).andExpect(content().string("Reflection message"));
    }

}
