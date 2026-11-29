package com.springbyexample.v2.runtimehints;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import com.springbyexample.v2.runtimehints.controller.RuntimeHintsController;
import com.springbyexample.v2.runtimehints.service.RuntimeHintsService;

/**
 * Tests for RuntimeHintsApplication.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest
public class RuntimeHintsApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldLoadApplicationContext() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBean(RuntimeHintsService.class)).isNotNull();
        assertThat(applicationContext.getBean(RuntimeHintsController.class)).isNotNull();
    }

}
