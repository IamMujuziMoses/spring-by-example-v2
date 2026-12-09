package com.springbyexample.v2.kotlintesting

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest

/**
 * Tests the Kotlin Testing Spring Boot application.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest
class KotlinTestingApplicationTest {

    @Autowired
    private lateinit var greetingService: GreetingService

    @Test
    fun shouldLoadApplicationContext() {
        assertThat(greetingService).isNotNull()
    }

    @Test
    fun shouldInjectGreetingFormatterIntoGreetingService() {
        assertThat(greetingService.greet("Moses")).isEqualTo("Hello, Moses!")
    }
}
