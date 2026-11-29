package com.springbyexample.v2.resourceconfiguration;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import com.springbyexample.v2.resourceconfiguration.controller.ResourceController;
import com.springbyexample.v2.resourceconfiguration.service.MessageResourceService;

/**
 * Tests for ResourceConfigurationApplication.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest
public class ResourceConfigurationApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void shouldLoadApplicationContext() {
        assertThat(applicationContext).isNotNull();
        assertThat(applicationContext.getBean(MessageResourceService.class)).isNotNull();
        assertThat(applicationContext.getBean(ResourceController.class)).isNotNull();
    }
}
