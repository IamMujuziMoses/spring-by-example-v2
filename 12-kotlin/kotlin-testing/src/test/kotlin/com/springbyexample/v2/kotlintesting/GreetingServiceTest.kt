package com.springbyexample.v2.kotlintesting

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Tests the GreetingService class.
 *
 * @author Mujuzi Moses
 */
class GreetingServiceTest {

    private lateinit var greetingService: GreetingService

    @BeforeEach
    fun setUp() {
        greetingService = GreetingService(GreetingFormatter())
    }

    @Test
    fun shouldReturnFormattedGreeting() {
        assertThat(greetingService.greet("Moses")).isEqualTo("Hello, Moses!")
    }

    @Test
    fun shouldReturnGreetingForDifferentNames() {
        assertThat(greetingService.greet("John")).isEqualTo("Hello, John!")
    }

    @Test
    fun shouldThrowIllegalArgumentExceptionWhenNameIsBlank() {
        assertThatThrownBy { greetingService.greet("") }.isInstanceOf(IllegalArgumentException::class.java)
    }

    @Test
    fun shouldThrowIllegalArgumentExceptionWhenNameContainsOnlyWhitespace() {
        assertThatThrownBy { greetingService.greet("   ") }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
