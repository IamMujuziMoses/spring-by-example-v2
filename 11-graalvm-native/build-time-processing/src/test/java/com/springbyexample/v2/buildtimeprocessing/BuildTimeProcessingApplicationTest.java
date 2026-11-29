package com.springbyexample.v2.buildtimeprocessing;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.springbyexample.v2.buildtimeprocessing.controller.BuildTimeProcessingController;
import com.springbyexample.v2.buildtimeprocessing.service.BuildTimeProcessingService;

/**
 * Tests for BuildTimeProcessingApplication.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest
public class BuildTimeProcessingApplicationTest {

    @Autowired
    private BuildTimeProcessingService buildTimeProcessingService;

    @Autowired
    private BuildTimeProcessingController buildTimeProcessingController;

    @Test
    void shouldLoadApplicationContext() {
        assertThat(buildTimeProcessingService).isNotNull();
        assertThat(buildTimeProcessingController).isNotNull();
    }
}
