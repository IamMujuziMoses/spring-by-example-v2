package com.springbyexample.v2.nativetesting.controller;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

/**
 * Tests the Native Testing REST endpoint.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
public class NativeTestingControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void shouldReturnMessage() {
        String response = restTemplate.getForObject("http://localhost:" + port + "/api/native/testing/message",
                String.class);

        assertThat(response).isEqualTo("Hello! Welcome to Spring Native Testing.");
    }
}
