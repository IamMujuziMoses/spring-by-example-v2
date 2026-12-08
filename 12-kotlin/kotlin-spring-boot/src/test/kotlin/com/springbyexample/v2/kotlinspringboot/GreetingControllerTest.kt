package com.springbyexample.v2.kotlinspringboot

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

/**
 * Tests the Kotlin Spring Boot greeting endpoint.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest
@AutoConfigureMockMvc
class GreetingControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun shouldLoadApplicationContext() {
        assertThat(mockMvc).isNotNull()
    }

    @Test
    fun shouldReturnGreetingForProvidedName() {
        mockMvc.get("/api/kotlin/spring-boot/greeting") { param("name", "Moses")
        }.andExpect {
            status { isOk() }
            content {
                string("Hello, Moses! Welcome to Kotlin and Spring Boot.")
            }
        }
    }

    @Test
    fun shouldReturnDefaultGreetingWhenNameIsNotProvided() {
        mockMvc.get("/api/kotlin/spring-boot/greeting")
            .andExpect {
                status { isOk() }
                content {
                    string("Hello, World! Welcome to Kotlin and Spring Boot.")
                }
            }
    }
}
