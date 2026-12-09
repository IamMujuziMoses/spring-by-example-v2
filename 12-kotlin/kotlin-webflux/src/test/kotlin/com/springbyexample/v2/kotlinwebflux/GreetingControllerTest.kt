package com.springbyexample.v2.kotlinwebflux

import org.assertj.core.api.AssertionsForInterfaceTypes.assertThat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.http.HttpStatus
import org.springframework.test.web.reactive.server.WebTestClient

/**
 * Tests the GreetingController endpoints.
 *
 * @author Mujuzi Moses
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class GreetingControllerTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Test
    fun shouldLoadApplicationContext() {
        // The test passes when the application context starts successfully.
    }

    @Test
    fun shouldReturnGreetingForProvidedName() {
        webTestClient.get().uri("/api/kotlin/webflux/greeting?name=Moses").exchange().expectStatus().isOk
            .expectBody(String::class.java)
            .isEqualTo("Hello, Moses! Welcome to Kotlin WebFlux.")
    }

    @Test
    fun shouldReturnDefaultGreetingWhenNameIsNotProvided() {
        webTestClient.get().uri("/api/kotlin/webflux/greeting").exchange().expectStatus().isOk
            .expectBody(String::class.java)
            .isEqualTo("Hello, World! Welcome to Kotlin WebFlux.")
    }

    @Test
    fun shouldReturnBadRequestWhenNameIsBlank() {
        webTestClient.get().uri("/api/kotlin/webflux/greeting?name=").exchange().expectStatus().isBadRequest
            .expectBody(String::class.java)
            .isEqualTo("Name must not be blank.")
    }

    @Test
    fun shouldReturnFallbackMessageWhenExceptionMessageIsNull() {
        val greetingService = Mockito.mock(GreetingService::class.java)
        val greetingController = GreetingController(greetingService)
        val response = greetingController.handleIllegalArgumentException(IllegalArgumentException(null as String?))

        assertEquals(HttpStatus.BAD_REQUEST, response.statusCode)
        assertEquals("Invalid request.", response.body)
    }

    @Test
    fun shouldReturnBadRequestWhenNameContainsOnlyWhitespace() {
        webTestClient.get()
            .uri { builder ->
                builder.path("/api/kotlin/webflux/greeting").queryParam("name", "  ").build() }
            .exchange()
            .expectStatus().isBadRequest
            .expectBody(String::class.java)
            .isEqualTo("Name must not be blank.")
    }

    @Test
    fun shouldReturnMultipleGreetingsAsJsonArray() {
        webTestClient.get().uri("/api/kotlin/webflux/greetings").exchange().expectStatus().isOk
            .expectHeader().contentTypeCompatibleWith("application/json")
            .expectBody()
            .json(
                """
                [
                    "Hello, Moses! Welcome to Kotlin WebFlux.",
                    "Hello, John! Welcome to Kotlin WebFlux.",
                    "Hello, Sarah! Welcome to Kotlin WebFlux."
                ]
                """.trimIndent()
            )
    }
}
